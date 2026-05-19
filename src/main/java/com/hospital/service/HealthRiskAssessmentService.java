package com.hospital.service;

import com.hospital.domain.entity.HealthData;
import com.hospital.domain.entity.HealthRiskAssessment;
import com.hospital.domain.entity.Patient;
import com.hospital.domain.entity.PatientRecord;
import com.hospital.mapper.HealthDataMapper;
import com.hospital.mapper.DiseaseTypeMapper;
import com.hospital.mapper.HealthRiskAssessmentMapper;
import com.hospital.mapper.MedicationRecordMapper;
import com.hospital.mapper.PatientMapper;
import com.hospital.util.HealthAssessmentUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 健康风险评估服务类
 * 实现"监测-评估-预警-随访"闭环业务流程
 */
@Slf4j
@Service
@Transactional
public class HealthRiskAssessmentService {
    
    @Autowired
    private HealthRiskAssessmentMapper assessmentRepository;
    
    @Autowired
    private HealthDataMapper healthDataRepository;
    
    @Autowired
    private MedicationRecordMapper medicationRecordRepository;
    
    @Autowired
    private com.hospital.mapper.PatientRecordMapper patientRecordRepository;

    @Autowired
    private PatientMapper patientRepository;

    @Autowired
    private DiseaseTypeMapper diseaseTypeRepository;

    /**
     * 为管理端列表展示填充关联对象（patient / patientRecord / diseaseType）。
     * 说明：前端列表列绑定使用 patient.name、patientRecord.diseaseType.diseaseName；
     * 若不填充，会出现“患者姓名/疾病类型整列为空”的现象。
     */
    private void fillRelations(List<HealthRiskAssessment> assessments) {
        if (assessments == null || assessments.isEmpty()) return;

        List<Long> patientIds = assessments.stream()
                .map(HealthRiskAssessment::getPatientId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, Patient> patientMap = patientIds.isEmpty()
                ? Map.of()
                : patientRepository.findAllById(patientIds).stream()
                .collect(Collectors.toMap(Patient::getId, p -> p, (a, b) -> a, HashMap::new));

        List<Long> recordIds = assessments.stream()
                .map(HealthRiskAssessment::getPatientRecordId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, PatientRecord> recordMap = recordIds.isEmpty()
                ? Map.of()
                : patientRecordRepository.selectBatchIds(recordIds).stream()
                .collect(Collectors.toMap(PatientRecord::getId, r -> r, (a, b) -> a, HashMap::new));

        List<Long> diseaseTypeIds = recordMap.values().stream()
                .map(PatientRecord::getDiseaseTypeId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        var diseaseTypeMap = diseaseTypeIds.isEmpty()
                ? Map.<Long, com.hospital.domain.entity.DiseaseType>of()
                : diseaseTypeRepository.selectBatchIds(diseaseTypeIds).stream()
                .collect(Collectors.toMap(com.hospital.domain.entity.DiseaseType::getId, d -> d, (a, b) -> a, HashMap::new));

        for (HealthRiskAssessment a : assessments) {
            if (a == null) continue;
            Patient p = a.getPatientId() == null ? null : patientMap.get(a.getPatientId());
            a.setPatient(p);

            PatientRecord pr = a.getPatientRecordId() == null ? null : recordMap.get(a.getPatientRecordId());
            if (pr != null) {
                pr.setPatient(p);
                if (pr.getDiseaseTypeId() != null) {
                    pr.setDiseaseType(diseaseTypeMap.get(pr.getDiseaseTypeId()));
                }
            }
            a.setPatientRecord(pr);
        }
    }
    
    /**
     * 自动评估患者健康风险
     * 这是"监测-评估-预警-随访"闭环的核心方法
     * 基于患者最近一次提交的健康数据实时评估风险
     */
    public HealthRiskAssessment autoAssess(Long patientId, Long patientRecordId) {
        // 1. 监测：按六个监测指标分别取最近一次数据，保证实时性
        List<HealthData> allData = healthDataRepository.findByPatientIdOrderByMeasureTimeDesc(patientId);
        allData = allData.stream()
                .filter(d -> d.getMeasureTime() != null)
                .toList();
        if (allData.isEmpty()) {
            throw new RuntimeException("暂无健康数据，无法自动评估");
        }

        Map<Integer, HealthData> latestByType = pickLatestByType(allData);
        Integer systolicRisk = normalizeRiskLevel(latestByType.get(1));
        Integer diastolicRisk = normalizeRiskLevel(latestByType.get(2));
        Integer fastingRisk = normalizeRiskLevel(latestByType.get(3));
        Integer postprandialRisk = normalizeRiskLevel(latestByType.get(4));
        Integer heartRateRisk = normalizeRiskLevel(latestByType.get(6));
        Integer weightRisk = normalizeRiskLevel(latestByType.get(5));

        // 2. 评估：按六项最新数据合并维度风险
        Integer bloodPressureRisk = Math.max(systolicRisk, diastolicRisk);
        Integer bloodSugarRisk = Math.max(fastingRisk, postprandialRisk);
        Integer medicationComplianceRisk = null;

        List<Integer> riskLevels = new ArrayList<>();
        riskLevels.add(bloodPressureRisk);
        riskLevels.add(bloodSugarRisk);
        riskLevels.add(weightRisk);
        riskLevels.add(heartRateRisk);

        // 3. 计算总体风险（基于六项指标最近一次记录）
        BigDecimal riskScore = HealthAssessmentUtil.calculateOverallRiskScore(riskLevels);
        Integer overallRiskLevel = HealthAssessmentUtil.determineOverallRiskLevel(riskScore);
        boolean hasHighRiskIndicator = riskLevels.stream().anyMatch(r -> r != null && r >= 3);
        boolean hasCriticalRiskIndicator = riskLevels.stream().anyMatch(r -> r != null && r >= 4);
        // 仅当六项指标中确有高风险因素时，才允许总体等级进入高/极高
        if (!hasHighRiskIndicator && overallRiskLevel >= 3) {
            overallRiskLevel = 2;
        }
        if (!hasCriticalRiskIndicator && overallRiskLevel >= 4) {
            overallRiskLevel = 3;
        }
        
        // 4. 生成评估结果（实时口径：覆盖该患者最近一条评估，避免列表出现历史重复）
        HealthRiskAssessment assessment = assessmentRepository.findLatestByPatientId(patientId).stream()
                .findFirst()
                .orElseGet(HealthRiskAssessment::new);
        assessment.setPatientId(patientId);
        assessment.setPatientRecordId(patientRecordId);
        assessment.setAssessmentDate(LocalDate.now());
        assessment.setAssessmentType(1); // 自动评估
        assessment.setOverallRiskLevel(overallRiskLevel);
        assessment.setRiskScore(riskScore);
        assessment.setBloodPressureRisk(bloodPressureRisk);
        assessment.setBloodSugarRisk(bloodSugarRisk);
        assessment.setWeightRisk(weightRisk);
        assessment.setMedicationComplianceRisk(medicationComplianceRisk);
        
        // 生成主要风险因素和建议措施
        String mainRiskFactors = generateMainRiskFactorsFromLatestSixMetrics(
                systolicRisk, diastolicRisk, fastingRisk, postprandialRisk, heartRateRisk, weightRisk);
        LocalDateTime latestMeasureTime = allData.get(0).getMeasureTime();
        String recommendations = generateRecommendationsByLatest(overallRiskLevel, mainRiskFactors, latestMeasureTime);
        
        assessment.setMainRiskFactors(mainRiskFactors);
        assessment.setAssessmentResult(generateAssessmentResult(overallRiskLevel, riskScore));
        assessment.setRecommendations(recommendations);
        
        // 5. 预警：如果风险等级≥3，标记为高风险
        if (overallRiskLevel >= 3) {
            log.warn("患者{}健康风险评估为高风险，风险等级：{}，风险评分：{}", 
                    patientId, overallRiskLevel, riskScore);
        }
        
        return assessmentRepository.save(assessment);
    }

    /**
     * 管理端列表口径：同一患者仅展示最新一条评估，避免历史记录重复干扰实时判断。
     */
    private List<HealthRiskAssessment> dedupeLatestByPatient(List<HealthRiskAssessment> all) {
        if (all == null || all.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Long, HealthRiskAssessment> latestMap = new HashMap<>();
        for (HealthRiskAssessment a : all) {
            if (a == null || a.getPatientId() == null) continue;
            HealthRiskAssessment old = latestMap.get(a.getPatientId());
            if (old == null || isAssessmentNewer(a, old)) {
                latestMap.put(a.getPatientId(), a);
            }
        }
        List<HealthRiskAssessment> latestList = new ArrayList<>(latestMap.values());
        latestList.sort((a1, a2) -> {
            LocalDate d1 = a1.getAssessmentDate();
            LocalDate d2 = a2.getAssessmentDate();
            if (d1 == null && d2 == null) return compareByIdDesc(a1, a2);
            if (d1 == null) return 1;
            if (d2 == null) return -1;
            int cmp = d2.compareTo(d1);
            return cmp != 0 ? cmp : compareByIdDesc(a1, a2);
        });
        return latestList;
    }

    private boolean isAssessmentNewer(HealthRiskAssessment a, HealthRiskAssessment b) {
        if (a == null) return false;
        if (b == null) return true;
        LocalDate ad = a.getAssessmentDate();
        LocalDate bd = b.getAssessmentDate();
        if (ad == null && bd == null) {
            return compareByIdDesc(a, b) < 0;
        }
        if (ad == null) return false;
        if (bd == null) return true;
        if (!ad.equals(bd)) {
            return ad.isAfter(bd);
        }
        return compareByIdDesc(a, b) < 0;
    }

    private int compareByIdDesc(HealthRiskAssessment a1, HealthRiskAssessment a2) {
        Long i1 = a1 == null ? null : a1.getId();
        Long i2 = a2 == null ? null : a2.getId();
        if (i1 == null && i2 == null) return 0;
        if (i1 == null) return 1;
        if (i2 == null) return -1;
        return i2.compareTo(i1);
    }

    private Integer normalizeRiskLevel(HealthData data) {
        if (data == null) return 1;
        Integer risk = data.getRiskLevel();
        if (risk != null && risk >= 1 && risk <= 4) {
            return risk;
        }
        Integer isNormal = data.getIsNormal();
        if (isNormal == null || isNormal == 1) return 1;
        if (isNormal == 2 || isNormal == 3) return 2;
        return 3;
    }

    private Map<Integer, HealthData> pickLatestByType(List<HealthData> allData) {
        Map<Integer, HealthData> latestByType = new HashMap<>();
        for (HealthData data : allData) {
            if (data == null || data.getDataType() == null) continue;
            if (!latestByType.containsKey(data.getDataType())) {
                latestByType.put(data.getDataType(), data);
            }
        }
        return latestByType;
    }

    private String generateMainRiskFactorsFromLatestSixMetrics(Integer systolicRisk,
                                                               Integer diastolicRisk,
                                                               Integer fastingRisk,
                                                               Integer postprandialRisk,
                                                               Integer heartRateRisk,
                                                               Integer weightRisk) {
        List<String> riskyIndicators = new ArrayList<>();
        // 风险因素仅展示“导致高风险”的指标（等级>=3）
        if (systolicRisk != null && systolicRisk >= 3) riskyIndicators.add("收缩压");
        if (diastolicRisk != null && diastolicRisk >= 3) riskyIndicators.add("舒张压");
        if (fastingRisk != null && fastingRisk >= 3) riskyIndicators.add("空腹血糖");
        if (postprandialRisk != null && postprandialRisk >= 3) riskyIndicators.add("餐后血糖");
        if (heartRateRisk != null && heartRateRisk >= 3) riskyIndicators.add("心率");
        if (weightRisk != null && weightRisk >= 3) riskyIndicators.add("体重");
        if (riskyIndicators.isEmpty()) {
            return "最近一次六项监测指标未发现高风险触发项";
        }
        return "导致高风险的指标：" + String.join("、", riskyIndicators);
    }

    private String generateRecommendationsByLatest(Integer overallRiskLevel, String mainRiskFactors, LocalDateTime measureTime) {
        StringBuilder recommendations = new StringBuilder();
        if (overallRiskLevel >= 4) {
            recommendations.append("【紧急建议】最近一次上报提示极高风险，建议立即就医。");
        } else if (overallRiskLevel >= 3) {
            recommendations.append("【重要建议】最近一次上报提示高风险，建议24小时内复测并联系医生。");
        } else if (overallRiskLevel >= 2) {
            recommendations.append("【一般建议】最近一次上报提示中风险，建议加强当天监测并按时用药。");
        } else {
            recommendations.append("【良好状态】最近一次上报风险较低，继续保持规律监测。");
        }
        if (measureTime != null) {
            recommendations.append("\n最近上报时间：").append(measureTime);
        }
        recommendations.append("\n主要关注：").append(mainRiskFactors);
        return recommendations.toString();
    }

    /**
     * 评估血压风险
     */
    private Integer assessBloodPressureRisk(List<HealthData> dataList) {
        BigDecimal latestSystolic = null;
        BigDecimal latestDiastolic = null;
        
        for (HealthData data : dataList) {
            if (data.getDataType() == 1 && latestSystolic == null) { // 收缩压
                latestSystolic = data.getDataValue();
            }
            if (data.getDataType() == 2 && latestDiastolic == null) { // 舒张压
                latestDiastolic = data.getDataValue();
            }
            if (latestSystolic != null && latestDiastolic != null) {
                break;
            }
        }
        
        if (latestSystolic != null && latestDiastolic != null) {
            return HealthAssessmentUtil.assessBloodPressureRisk(latestSystolic, latestDiastolic);
        }
        
        return null;
    }
    
    /**
     * 评估血糖风险
     */
    private Integer assessBloodSugarRisk(List<HealthData> dataList) {
        BigDecimal latestFasting = null;
        BigDecimal latestPostprandial = null;
        
        for (HealthData data : dataList) {
            if (data.getDataType() == 3 && latestFasting == null) { // 空腹血糖
                latestFasting = data.getDataValue();
            }
            if (data.getDataType() == 4 && latestPostprandial == null) { // 餐后血糖
                latestPostprandial = data.getDataValue();
            }
        }
        
        if (latestFasting != null) {
            return HealthAssessmentUtil.assessBloodSugarRisk(latestFasting, true);
        } else if (latestPostprandial != null) {
            return HealthAssessmentUtil.assessBloodSugarRisk(latestPostprandial, false);
        }
        
        return null;
    }
    
    /**
     * 评估体重风险（简化处理）
     */
    private Integer assessWeightRisk(List<HealthData> dataList) {
        // 这里可以根据BMI等指标评估，暂时返回低风险
        return 1;
    }
    
    /**
     * 评估用药依从性风险
     */
    private Integer assessMedicationCompliance(Long patientId) {
        // 简化处理：查询用药记录，如果有很多未按时用药的记录，则风险较高
        // 这里暂时返回低风险，实际应该根据用药记录评估
        return 1;
    }
    
    /**
     * 生成主要风险因素
     */
    private String generateMainRiskFactors(Integer bpRisk, Integer bsRisk, 
                                           Integer weightRisk, Integer complianceRisk) {
        List<String> factors = new ArrayList<>();
        
        if (bpRisk != null && bpRisk >= 3) {
            factors.add("血压异常");
        }
        if (bsRisk != null && bsRisk >= 3) {
            factors.add("血糖异常");
        }
        if (weightRisk != null && weightRisk >= 3) {
            factors.add("体重异常");
        }
        if (complianceRisk != null && complianceRisk >= 3) {
            factors.add("用药依从性差");
        }
        
        return factors.isEmpty() ? "无明显风险因素" : String.join("、", factors);
    }
    
    /**
     * 生成建议措施
     */
    private String generateRecommendations(Integer overallRiskLevel, String mainRiskFactors) {
        StringBuilder recommendations = new StringBuilder();
        
        if (overallRiskLevel >= 4) {
            recommendations.append("【紧急建议】风险等级极高，建议立即就医，进行专业诊疗。");
        } else if (overallRiskLevel >= 3) {
            recommendations.append("【重要建议】风险等级较高，建议尽快安排随访，调整治疗方案。");
        } else if (overallRiskLevel >= 2) {
            recommendations.append("【一般建议】存在中等风险，建议加强监测，注意生活方式调整。");
        } else {
            recommendations.append("【良好状态】当前风险较低，继续保持良好的生活习惯和用药依从性。");
        }
        
        recommendations.append("\n主要关注：").append(mainRiskFactors);
        
        return recommendations.toString();
    }
    
    /**
     * 生成评估结果描述
     */
    private String generateAssessmentResult(Integer overallRiskLevel, BigDecimal riskScore) {
        String[] levelNames = {"低风险", "中风险", "高风险", "极高风险"};
        String levelName = overallRiskLevel <= 4 ? levelNames[overallRiskLevel - 1] : "未知";
        
        return String.format("健康风险评估结果：%s（风险评分：%.2f分）", levelName, riskScore);
    }
    
    /**
     * 根据ID查询评估记录
     */
    @Transactional(readOnly = true)
    public HealthRiskAssessment findById(Long id) {
        return assessmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("评估记录不存在"));
    }
    
    /**
     * 查询患者最新的评估记录
     */
    @Transactional(readOnly = true)
    public HealthRiskAssessment findLatestByPatientId(Long patientId) {
        List<HealthRiskAssessment> assessments = assessmentRepository.findLatestByPatientId(patientId);
        if (assessments.isEmpty()) return null;
        fillRelations(assessments);
        return assessments.get(0);
    }
    
    /**
     * 查询高风险患者
     */
    @Transactional(readOnly = true)
    public List<HealthRiskAssessment> findHighRiskPatients(int days) {
        LocalDate startDate = LocalDate.now().minusDays(days);
        List<HealthRiskAssessment> list = dedupeLatestByPatient(assessmentRepository.findHighRiskPatients(startDate));
        fillRelations(list);
        return list;
    }
    
    /**
     * 保存评估记录
     */
    public HealthRiskAssessment save(HealthRiskAssessment assessment) {
        return assessmentRepository.save(assessment);
    }
    
    /**
     * 查询评估历史（分页）
     */
    @Transactional(readOnly = true)
    public org.springframework.data.domain.Page<HealthRiskAssessment> findHistory(
            Long patientId, Long patientRecordId, Integer riskLevel,
            Integer page, Integer size) {
        org.springframework.data.domain.Pageable pageable = 
                org.springframework.data.domain.PageRequest.of(page - 1, size);
        
        if (patientId != null) {
            List<HealthRiskAssessment> all = assessmentRepository.findByPatientIdOrderByAssessmentDateDesc(patientId);
            fillRelations(all);
            if (riskLevel != null) {
                all = all.stream()
                        .filter(a -> a.getOverallRiskLevel() != null && a.getOverallRiskLevel().equals(riskLevel))
                        .collect(java.util.stream.Collectors.toList());
            }
            int start = (int) pageable.getOffset();
            int end = Math.min((start + pageable.getPageSize()), all.size());
            return new org.springframework.data.domain.PageImpl<>(
                    all.subList(start, end), pageable, all.size());
        } else if (patientRecordId != null) {
            List<HealthRiskAssessment> all = assessmentRepository.findByPatientRecordIdOrderByAssessmentDateDesc(patientRecordId);
            fillRelations(all);
            if (riskLevel != null) {
                all = all.stream()
                        .filter(a -> a.getOverallRiskLevel() != null && a.getOverallRiskLevel().equals(riskLevel))
                        .collect(java.util.stream.Collectors.toList());
            }
            int start = (int) pageable.getOffset();
            int end = Math.min((start + pageable.getPageSize()), all.size());
            return new org.springframework.data.domain.PageImpl<>(
                    all.subList(start, end), pageable, all.size());
        } else {
            // 查询所有
            List<HealthRiskAssessment> all = assessmentRepository.findAll();
            fillRelations(all);
            if (riskLevel != null) {
                all = all.stream()
                        .filter(a -> a.getOverallRiskLevel() != null && a.getOverallRiskLevel().equals(riskLevel))
                        .collect(java.util.stream.Collectors.toList());
            }
            int start = (int) pageable.getOffset();
            int end = Math.min((start + pageable.getPageSize()), all.size());
            return new org.springframework.data.domain.PageImpl<>(
                    all.subList(start, end), pageable, all.size());
        }
    }
    
    /**
     * 分页查询风险评估列表（支持按患者姓名和风险等级筛选）
     */
    @Transactional(readOnly = true)
    public org.springframework.data.domain.Page<HealthRiskAssessment> findPage(
            String patientName, Integer riskLevel, Integer page, Integer size) {
        org.springframework.data.domain.Pageable pageable = 
                org.springframework.data.domain.PageRequest.of(page - 1, size);
        
        List<HealthRiskAssessment> all = dedupeLatestByPatient(assessmentRepository.findAll());
        fillRelations(all);
        
        // 按患者姓名筛选
        if (patientName != null && !patientName.trim().isEmpty()) {
            all = all.stream()
                    .filter(a -> a.getPatient() != null && 
                            a.getPatient().getName() != null &&
                            a.getPatient().getName().contains(patientName.trim()))
                    .collect(java.util.stream.Collectors.toList());
        }
        
        // 按风险等级筛选
        if (riskLevel != null) {
            all = all.stream()
                    .filter(a -> a.getOverallRiskLevel() != null && 
                            a.getOverallRiskLevel().equals(riskLevel))
                    .collect(java.util.stream.Collectors.toList());
        }
        
        // 按评估日期倒序排序
        all.sort((a1, a2) -> {
            if (a1.getAssessmentDate() == null && a2.getAssessmentDate() == null) return 0;
            if (a1.getAssessmentDate() == null) return 1;
            if (a2.getAssessmentDate() == null) return -1;
            return a2.getAssessmentDate().compareTo(a1.getAssessmentDate());
        });
        
        // 分页
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), all.size());
        return new org.springframework.data.domain.PageImpl<>(
                all.subList(start, end), pageable, all.size());
    }
    
    /**
     * 获取评估趋势分析
     */
    @Transactional(readOnly = true)
    public Object getTrendAnalysis(Long patientId, int months) {
        LocalDate startDate = LocalDate.now().minusMonths(months);
        List<HealthRiskAssessment> assessments = assessmentRepository.findByPatientIdOrderByAssessmentDateDesc(patientId);
        
        assessments = assessments.stream()
                .filter(a -> !a.getAssessmentDate().isBefore(startDate))
                .collect(java.util.stream.Collectors.toList());
        
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("dates", assessments.stream()
                .map(a -> a.getAssessmentDate().toString())
                .collect(java.util.stream.Collectors.toList()));
        result.put("riskScores", assessments.stream()
                .map(a -> a.getRiskScore().doubleValue())
                .collect(java.util.stream.Collectors.toList()));
        result.put("riskLevels", assessments.stream()
                .map(a -> a.getOverallRiskLevel())
                .collect(java.util.stream.Collectors.toList()));
        result.put("data", assessments.stream()
                .map(a -> {
                    java.util.Map<String, Object> item = new java.util.HashMap<>();
                    item.put("date", a.getAssessmentDate().toString());
                    item.put("riskScore", a.getRiskScore().doubleValue());
                    item.put("riskLevel", a.getOverallRiskLevel());
                    item.put("bloodPressureRisk", a.getBloodPressureRisk());
                    item.put("bloodSugarRisk", a.getBloodSugarRisk());
                    return item;
                })
                .collect(java.util.stream.Collectors.toList()));
        
        return result;
    }
    
    /**
     * 生成详细评估报告
     */
    @Transactional(readOnly = true)
    public Object generateDetailedReport(Long assessmentId) {
        HealthRiskAssessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new RuntimeException("评估记录不存在"));
        
        java.util.Map<String, Object> report = new java.util.HashMap<>();
        report.put("assessment", assessment);
        report.put("riskLevelName", getRiskLevelName(assessment.getOverallRiskLevel()));
        report.put("recommendations", assessment.getRecommendations());
        report.put("mainRiskFactors", assessment.getMainRiskFactors());
        
        // 获取患者最近的健康数据
        List<HealthData> recentData = healthDataRepository.findByPatientIdOrderByMeasureTimeDesc(assessment.getPatientId());
        recentData = recentData.stream()
                .limit(10)
                .collect(java.util.stream.Collectors.toList());
        report.put("recentHealthData", recentData);
        
        return report;
    }
    
    /**
     * 获取风险等级名称
     */
    private String getRiskLevelName(Integer riskLevel) {
        if (riskLevel == null) return "未知";
        switch (riskLevel) {
            case 1: return "低风险";
            case 2: return "中风险";
            case 3: return "高风险";
            case 4: return "极高风险";
            default: return "未知";
        }
    }
    
    /**
     * 更新评估记录
     */
    public HealthRiskAssessment update(HealthRiskAssessment assessment) {
        HealthRiskAssessment existing = assessmentRepository.findById(assessment.getId())
                .orElseThrow(() -> new RuntimeException("评估记录不存在"));
        
        // 更新字段
        if (assessment.getOverallRiskLevel() != null) {
            existing.setOverallRiskLevel(assessment.getOverallRiskLevel());
        }
        if (assessment.getRiskScore() != null) {
            existing.setRiskScore(assessment.getRiskScore());
        }
        if (assessment.getBloodPressureRisk() != null) {
            existing.setBloodPressureRisk(assessment.getBloodPressureRisk());
        }
        if (assessment.getBloodSugarRisk() != null) {
            existing.setBloodSugarRisk(assessment.getBloodSugarRisk());
        }
        if (assessment.getWeightRisk() != null) {
            existing.setWeightRisk(assessment.getWeightRisk());
        }
        if (assessment.getMedicationComplianceRisk() != null) {
            existing.setMedicationComplianceRisk(assessment.getMedicationComplianceRisk());
        }
        if (assessment.getMainRiskFactors() != null) {
            existing.setMainRiskFactors(assessment.getMainRiskFactors());
        }
        if (assessment.getAssessmentResult() != null) {
            existing.setAssessmentResult(assessment.getAssessmentResult());
        }
        if (assessment.getRecommendations() != null) {
            existing.setRecommendations(assessment.getRecommendations());
        }
        if (assessment.getReportGenerated() != null) {
            existing.setReportGenerated(assessment.getReportGenerated());
        }
        
        return assessmentRepository.save(existing);
    }
    
    /**
     * 删除评估记录
     */
    public void delete(Long id) {
        assessmentRepository.deleteById(id);
    }
    
    /**
     * 批量评估患者
     */
    public Object batchAssess(List<Long> patientRecordIds) {
        if (patientRecordIds == null || patientRecordIds.isEmpty()) {
            throw new RuntimeException("患者档案ID列表不能为空");
        }
        
        int successCount = 0;
        int failCount = 0;
        java.util.List<String> errors = new java.util.ArrayList<>();
        
        for (Long recordId : patientRecordIds) {
            try {
                // 从patientRecord获取patientId
                com.hospital.domain.entity.PatientRecord record = patientRecordRepository.findById(recordId)
                        .orElseThrow(() -> new RuntimeException("患者档案不存在，ID: " + recordId));
                
                if (record.getPatientId() == null) {
                    throw new RuntimeException("患者档案缺少患者ID");
                }
                
                autoAssess(record.getPatientId(), recordId);
                successCount++;
            } catch (Exception e) {
                failCount++;
                errors.add("档案ID " + recordId + ": " + e.getMessage());
                log.error("批量评估失败，档案ID: {}", recordId, e);
            }
        }
        
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("total", patientRecordIds.size());
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("errors", errors);
        result.put("message", "批量评估完成，成功：" + successCount + "，失败：" + failCount);
        
        return result;
    }
}

