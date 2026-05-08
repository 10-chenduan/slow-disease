package com.hospital.service;

import com.hospital.domain.entity.HealthData;
import com.hospital.domain.entity.Patient;
import com.hospital.mapper.HealthDataMapper;
import com.hospital.mapper.PatientMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 健康数据服务类
 */
@Slf4j
@Service
@Transactional
public class HealthDataService {
    
    @Autowired
    private HealthDataMapper healthDataRepository;

    @Autowired
    private PatientMapper patientRepository;

    private void fillPatient(List<HealthData> list) {
        if (list == null || list.isEmpty()) return;
        List<Long> ids = list.stream()
                .map(HealthData::getPatientId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (ids.isEmpty()) return;
        Map<Long, Patient> map = patientRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Patient::getId, p -> p, (a, b) -> a, HashMap::new));
        for (HealthData d : list) {
            if (d != null && d.getPatientId() != null) {
                d.setPatient(map.get(d.getPatientId()));
            }
        }
    }
    
    @Value("${app.health-assessment.blood-pressure.systolic-normal-min:90}")
    private Integer systolicNormalMin;
    
    @Value("${app.health-assessment.blood-pressure.systolic-normal-max:140}")
    private Integer systolicNormalMax;
    
    @Value("${app.health-assessment.blood-pressure.diastolic-normal-min:60}")
    private Integer diastolicNormalMin;
    
    @Value("${app.health-assessment.blood-pressure.diastolic-normal-max:90}")
    private Integer diastolicNormalMax;
    
    @Value("${app.health-assessment.blood-sugar.fasting-normal-min:3.9}")
    private BigDecimal fastingNormalMin;
    
    @Value("${app.health-assessment.blood-sugar.fasting-normal-max:6.1}")
    private BigDecimal fastingNormalMax;
    
    @Value("${app.health-assessment.blood-sugar.postprandial-normal-min:3.9}")
    private BigDecimal postprandialNormalMin;
    
    @Value("${app.health-assessment.blood-sugar.postprandial-normal-max:7.8}")
    private BigDecimal postprandialNormalMax;
    
    /**
     * 保存健康数据并自动评估
     */
    public HealthData save(HealthData healthData) {
        // 自动评估数据是否正常
        assessHealthData(healthData);
        
        // 计算风险等级
        calculateRiskLevel(healthData);
        
        return healthDataRepository.save(healthData);
    }
    
    /**
     * 评估健康数据是否正常
     */
    private void assessHealthData(HealthData healthData) {
        Integer dataType = healthData.getDataType();
        BigDecimal dataValue = healthData.getDataValue();
        
        // 1-血压（收缩压），2-血压（舒张压）
        if (dataType == 1) { // 收缩压
            if (dataValue.compareTo(new BigDecimal(systolicNormalMax)) > 0) {
                healthData.setIsNormal(2); // 偏高
            } else if (dataValue.compareTo(new BigDecimal(systolicNormalMin)) < 0) {
                healthData.setIsNormal(3); // 偏低
            } else {
                healthData.setIsNormal(1); // 正常
            }
        } else if (dataType == 2) { // 舒张压
            if (dataValue.compareTo(new BigDecimal(diastolicNormalMax)) > 0) {
                healthData.setIsNormal(2); // 偏高
            } else if (dataValue.compareTo(new BigDecimal(diastolicNormalMin)) < 0) {
                healthData.setIsNormal(3); // 偏低
            } else {
                healthData.setIsNormal(1); // 正常
            }
        } else if (dataType == 3) { // 空腹血糖
            if (dataValue.compareTo(fastingNormalMax) > 0) {
                healthData.setIsNormal(2); // 偏高
            } else if (dataValue.compareTo(fastingNormalMin) < 0) {
                healthData.setIsNormal(3); // 偏低
            } else {
                healthData.setIsNormal(1); // 正常
            }
        } else if (dataType == 4) { // 餐后血糖
            if (dataValue.compareTo(postprandialNormalMax) > 0) {
                healthData.setIsNormal(2); // 偏高
            } else if (dataValue.compareTo(postprandialNormalMin) < 0) {
                healthData.setIsNormal(3); // 偏低
            } else {
                healthData.setIsNormal(1); // 正常
            }
        } else {
            // 其他类型暂时设为正常
            healthData.setIsNormal(1);
        }
    }
    
    /**
     * 计算风险等级
     */
    private void calculateRiskLevel(HealthData healthData) {
        Integer isNormal = healthData.getIsNormal();
        if (isNormal == null) {
            healthData.setRiskLevel(1); // 低风险
            return;
        }
        
        // 根据是否正常判断风险等级
        if (isNormal == 1) {
            healthData.setRiskLevel(1); // 低风险
        } else if (isNormal == 2 || isNormal == 3) {
            healthData.setRiskLevel(2); // 中风险
        } else {
            healthData.setRiskLevel(3); // 高风险
        }
    }
    
    /**
     * 根据患者ID和数据类型查询
     */
    @Transactional(readOnly = true)
    public List<HealthData> findByPatientIdAndDataType(Long patientId, Integer dataType) {
        if (dataType != null) {
            return healthDataRepository.findByPatientIdAndDataTypeOrderByMeasureTimeDesc(patientId, dataType);
        } else {
            return healthDataRepository.findByPatientIdOrderByMeasureTimeDesc(patientId);
        }
    }
    
    /**
     * 查询指定时间范围内的数据
     */
    @Transactional(readOnly = true)
    public List<HealthData> findByTimeRange(Long patientId, Integer dataType, 
                                             LocalDateTime startTime, LocalDateTime endTime) {
        return healthDataRepository.findByPatientIdAndDataTypeAndTimeRange(
                patientId, dataType, startTime, endTime);
    }
    
    /**
     * 查询异常数据
     */
    @Transactional(readOnly = true)
    public List<HealthData> findAbnormalData(Long patientId) {
        return healthDataRepository.findAbnormalData(patientId);
    }
    
    /**
     * 查询最近N天的数据
     */
    @Transactional(readOnly = true)
    public List<HealthData> findRecentData(Long patientId, Integer dataType, int days) {
        LocalDateTime startTime = LocalDateTime.now().minusDays(days);
        return healthDataRepository.findRecentData(patientId, dataType, startTime);
    }
    
    /**
     * 统计健康数据
     */
    @Transactional(readOnly = true)
    public Object getStatistics(Long patientId, Integer dataType, 
                                java.time.LocalDate startDate, java.time.LocalDate endDate) {
        List<HealthData> allData = healthDataRepository.findAll();
        List<HealthData> filtered = allData.stream()
                .filter(d -> patientId == null || d.getPatientId().equals(patientId))
                .filter(d -> dataType == null || d.getDataType().equals(dataType))
                .filter(d -> startDate == null || !d.getMeasureTime().toLocalDate().isBefore(startDate))
                .filter(d -> endDate == null || !d.getMeasureTime().toLocalDate().isAfter(endDate))
                .toList();
        
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("total", filtered.size());
        stats.put("byType", filtered.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        d -> d.getDataType(),
                        java.util.stream.Collectors.counting())));
        stats.put("abnormalCount", filtered.stream()
                .filter(d -> d.getIsNormal() != null && d.getIsNormal() != 1)
                .count());
        return stats;
    }
    
    /**
     * 获取趋势分析数据（用于图表展示）
     */
    @Transactional(readOnly = true)
    public Object getTrendAnalysis(Long patientId, Integer dataType, int days) {
        LocalDateTime startTime = LocalDateTime.now().minusDays(days);
        List<HealthData> dataList = healthDataRepository.findRecentData(patientId, dataType, startTime);

        // 为保证前端 xAxis 的分类数量与 series 的数据数量严格一致：
        // - 不再对 dates 做 distinct 去重（避免重复日期导致 dates 与 values 数量不一致）
        // - 按测量时间升序排列，保证折线从左到右时间顺序正确
        dataList = dataList.stream()
                .sorted(java.util.Comparator.comparing(HealthData::getMeasureTime))
                .toList();

        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("dates", dataList.stream()
                .map(d -> d.getMeasureTime().toString())
                .collect(java.util.stream.Collectors.toList()));
        result.put("values", dataList.stream()
                .map(d -> d.getDataValue().doubleValue())
                .collect(java.util.stream.Collectors.toList()));
        result.put("data", dataList.stream()
                .map(d -> {
                    java.util.Map<String, Object> item = new java.util.HashMap<>();
                    item.put("id", d.getId());
                    item.put("date", d.getMeasureTime().toLocalDate().toString());
                    item.put("measureTime", d.getMeasureTime().toString());
                    item.put("value", d.getDataValue().doubleValue());
                    item.put("isNormal", d.getIsNormal());
                    item.put("riskLevel", d.getRiskLevel());
                    item.put("remark", d.getRemark());
                    return item;
                })
                .collect(java.util.stream.Collectors.toList()));
        
        // 计算平均值、最大值、最小值
        if (!dataList.isEmpty()) {
            double avg = dataList.stream()
                    .mapToDouble(d -> d.getDataValue().doubleValue())
                    .average()
                    .orElse(0.0);
            double max = dataList.stream()
                    .mapToDouble(d -> d.getDataValue().doubleValue())
                    .max()
                    .orElse(0.0);
            double min = dataList.stream()
                    .mapToDouble(d -> d.getDataValue().doubleValue())
                    .min()
                    .orElse(0.0);
            
            result.put("average", avg);
            result.put("max", max);
            result.put("min", min);
        }
        
        return result;
    }
    
    /**
     * 获取预警数据（异常数据预警）
     */
    @Transactional(readOnly = true)
    public List<HealthData> getAlerts(Long patientId, Integer riskLevel) {
        List<HealthData> abnormalData = healthDataRepository.findAbnormalData(patientId);
        
        if (riskLevel != null) {
            return abnormalData.stream()
                    .filter(d -> d.getRiskLevel() != null && d.getRiskLevel() >= riskLevel)
                    .collect(java.util.stream.Collectors.toList());
        }
        
        return abnormalData;
    }
    
    /**
     * 数据对比（对比不同时间段的数据）
     */
    @Transactional(readOnly = true)
    public Object compareData(Long patientId, Integer dataType, 
                              LocalDateTime period1Start, LocalDateTime period1End,
                              LocalDateTime period2Start, LocalDateTime period2End) {
        List<HealthData> period1Data = healthDataRepository.findByPatientIdAndDataTypeAndTimeRange(
                patientId, dataType, period1Start, period1End);
        List<HealthData> period2Data = healthDataRepository.findByPatientIdAndDataTypeAndTimeRange(
                patientId, dataType, period2Start, period2End);
        
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        
        // 计算各期间的平均值
        double avg1 = period1Data.isEmpty() ? 0 : 
                period1Data.stream().mapToDouble(d -> d.getDataValue().doubleValue()).average().orElse(0.0);
        double avg2 = period2Data.isEmpty() ? 0 : 
                period2Data.stream().mapToDouble(d -> d.getDataValue().doubleValue()).average().orElse(0.0);
        
        result.put("period1", java.util.Map.of(
                "start", period1Start.toString(),
                "end", period1End.toString(),
                "count", period1Data.size(),
                "average", avg1
        ));
        result.put("period2", java.util.Map.of(
                "start", period2Start.toString(),
                "end", period2End.toString(),
                "count", period2Data.size(),
                "average", avg2
        ));
        result.put("change", avg2 - avg1);
        result.put("changePercent", avg1 != 0 ? ((avg2 - avg1) / avg1 * 100) : 0);
        
        return result;
    }
    
    /**
     * 批量保存健康数据
     */
    public List<HealthData> saveBatch(List<HealthData> dataList) {
        dataList.forEach(this::save);
        return dataList;
    }
    
    /**
     * 根据ID查询健康数据
     */
    @Transactional(readOnly = true)
    public HealthData findById(Long id) {
        return healthDataRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("健康数据不存在"));
    }
    
    /**
     * 更新健康数据
     */
    public HealthData update(HealthData healthData) {
        HealthData existing = healthDataRepository.findById(healthData.getId())
                .orElseThrow(() -> new RuntimeException("健康数据不存在"));
        
        // 更新字段
        if (healthData.getDataType() != null) {
            existing.setDataType(healthData.getDataType());
        }
        if (healthData.getDataValue() != null) {
            existing.setDataValue(healthData.getDataValue());
        }
        if (healthData.getMeasureTime() != null) {
            existing.setMeasureTime(healthData.getMeasureTime());
        }
        if (healthData.getRemark() != null) {
            existing.setRemark(healthData.getRemark());
        }
        
        // 重新评估数据
        assessHealthData(existing);
        calculateRiskLevel(existing);
        
        return healthDataRepository.save(existing);
    }
    
    /**
     * 删除健康数据
     */
    public void delete(Long id) {
        healthDataRepository.deleteById(id);
    }
    
    /**
     * 分页查询健康数据
     */
    @Transactional(readOnly = true)
    public org.springframework.data.domain.Page<HealthData> findPage(
            Long patientId, Integer dataType, 
            java.time.LocalDate startDate, java.time.LocalDate endDate,
            Integer page, Integer size) {
        org.springframework.data.domain.Pageable pageable = 
                org.springframework.data.domain.PageRequest.of(page - 1, size);
        
        // 由于Repository没有分页查询方法，这里使用内存分页
        List<HealthData> allData = healthDataRepository.findAll();
        
        // 过滤条件
        if (patientId != null) {
            allData = allData.stream()
                    .filter(d -> d.getPatientId() != null && d.getPatientId().equals(patientId))
                    .toList();
        }
        if (dataType != null) {
            allData = allData.stream()
                    .filter(d -> d.getDataType() != null && d.getDataType().equals(dataType))
                    .toList();
        }
        if (startDate != null) {
            allData = allData.stream()
                    .filter(d -> d.getMeasureTime() != null && 
                            !d.getMeasureTime().toLocalDate().isBefore(startDate))
                    .toList();
        }
        if (endDate != null) {
            allData = allData.stream()
                    .filter(d -> d.getMeasureTime() != null && 
                            !d.getMeasureTime().toLocalDate().isAfter(endDate))
                    .toList();
        }
        
        // 按测量时间倒序排序
        allData = allData.stream()
                .sorted((a, b) -> {
                    if (a.getMeasureTime() == null && b.getMeasureTime() == null) return 0;
                    if (a.getMeasureTime() == null) return 1;
                    if (b.getMeasureTime() == null) return -1;
                    return b.getMeasureTime().compareTo(a.getMeasureTime());
                })
                .toList();
        
        // 内存分页
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), allData.size());
        List<HealthData> pageContent = allData.subList(start, end);

        // 填充患者信息（医护端表格列使用 patient.name）
        fillPatient(pageContent);
        
        return new org.springframework.data.domain.PageImpl<>(pageContent, pageable, allData.size());
    }
}

