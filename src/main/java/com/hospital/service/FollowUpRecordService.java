package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.domain.entity.FollowUpRecord;
import com.hospital.domain.entity.PatientRecord;
import com.hospital.mapper.FollowUpRecordMapper;
import com.hospital.mapper.PatientRecordMapper;
import com.hospital.mapper.DoctorMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * 随访记录服务类
 */
@Slf4j
@Service
@Transactional
public class FollowUpRecordService {
    
    @Autowired
    private FollowUpRecordMapper followUpRecordRepository;
    
    @Autowired
    private PatientRecordMapper patientRecordRepository;
    
    @Autowired
    private DoctorMapper doctorRepository;
    
    /**
     * 创建随访记录
     */
    public FollowUpRecord save(FollowUpRecord followUpRecord) {
        if (followUpRecord.getPatientRecordId() == null) {
            throw new RuntimeException("患者档案ID不能为空");
        }
        // 验证患者档案是否存在
        PatientRecord patientRecord = patientRecordRepository.findById(followUpRecord.getPatientRecordId())
                .orElseThrow(() -> new RuntimeException("患者档案不存在"));
        if (patientRecord.getPatientId() == null) {
            throw new RuntimeException("患者档案缺少患者ID，无法创建随访");
        }

        if (followUpRecord.getDoctorId() == null) {
            followUpRecord.setDoctorId(patientRecord.getDoctorId());
        }
        if (followUpRecord.getDoctorId() == null) {
            throw new RuntimeException("随访医生ID不能为空");
        }
        
        // 验证医生是否存在
        doctorRepository.findById(followUpRecord.getDoctorId())
                .orElseThrow(() -> new RuntimeException("医生不存在"));
        
        // 保存随访记录
        FollowUpRecord saved = followUpRecordRepository.save(followUpRecord);
        
        // 如果设置了下次随访日期，更新患者档案的下次随访日期
        if (followUpRecord.getNextFollowUpDate() != null) {
            patientRecord.setNextFollowUpDate(followUpRecord.getNextFollowUpDate());
            patientRecordRepository.save(patientRecord);
        } else {
            // 如果没有设置，根据随访频率自动计算
            if (patientRecord.getFollowUpFrequency() != null) {
                LocalDate nextDate = followUpRecord.getFollowUpDate().plusDays(patientRecord.getFollowUpFrequency());
                patientRecord.setNextFollowUpDate(nextDate);
                patientRecordRepository.save(patientRecord);
            }
        }
        
        return saved;
    }
    
    /**
     * 更新随访记录
     */
    public FollowUpRecord update(FollowUpRecord followUpRecord) {
        FollowUpRecord existing = followUpRecordRepository.findById(followUpRecord.getId())
                .orElseThrow(() -> new RuntimeException("随访记录不存在"));
        
        // 更新字段
        if (followUpRecord.getFollowUpDate() != null) {
            existing.setFollowUpDate(followUpRecord.getFollowUpDate());
        }
        if (followUpRecord.getFollowUpMethod() != null) {
            existing.setFollowUpMethod(followUpRecord.getFollowUpMethod());
        }
        if (followUpRecord.getDoctorId() != null) {
            doctorRepository.findById(followUpRecord.getDoctorId())
                    .orElseThrow(() -> new RuntimeException("医生不存在"));
            existing.setDoctorId(followUpRecord.getDoctorId());
        }
        if (followUpRecord.getChiefComplaint() != null) {
            existing.setChiefComplaint(followUpRecord.getChiefComplaint());
        }
        if (followUpRecord.getPresentIllness() != null) {
            existing.setPresentIllness(followUpRecord.getPresentIllness());
        }
        if (followUpRecord.getPhysicalExamination() != null) {
            existing.setPhysicalExamination(followUpRecord.getPhysicalExamination());
        }
        if (followUpRecord.getAuxiliaryExamination() != null) {
            existing.setAuxiliaryExamination(followUpRecord.getAuxiliaryExamination());
        }
        if (followUpRecord.getDiagnosis() != null) {
            existing.setDiagnosis(followUpRecord.getDiagnosis());
        }
        if (followUpRecord.getTreatmentPlan() != null) {
            existing.setTreatmentPlan(followUpRecord.getTreatmentPlan());
        }
        if (followUpRecord.getMedicalAdvice() != null) {
            existing.setMedicalAdvice(followUpRecord.getMedicalAdvice());
        }
        if (followUpRecord.getLifestyleGuidance() != null) {
            existing.setLifestyleGuidance(followUpRecord.getLifestyleGuidance());
        }
        if (followUpRecord.getNextFollowUpDate() != null) {
            existing.setNextFollowUpDate(followUpRecord.getNextFollowUpDate());
        }
        if (followUpRecord.getFollowUpResult() != null) {
            existing.setFollowUpResult(followUpRecord.getFollowUpResult());
        }
        if (followUpRecord.getRemark() != null) {
            existing.setRemark(followUpRecord.getRemark());
        }
        
        return followUpRecordRepository.save(existing);
    }
    
    /**
     * 根据ID查询随访记录（带关联实体）
     */
    @Transactional(readOnly = true)
    public FollowUpRecord findById(Long id) {
        return followUpRecordRepository.findByIdWithRelations(id)
                .orElseThrow(() -> new RuntimeException("随访记录不存在"));
    }
    
    /**
     * 根据患者档案ID查询所有随访记录
     */
    @Transactional(readOnly = true)
    public List<FollowUpRecord> findByPatientRecordId(Long patientRecordId) {
        return followUpRecordRepository.findByPatientRecordId(patientRecordId);
    }
    
    /**
     * 分页查询随访记录
     */
    @Transactional(readOnly = true)
    public org.springframework.data.domain.Page<FollowUpRecord> findPage(Long patientRecordId, Long doctorId,
                                          LocalDate startDate, LocalDate endDate,
                                          Integer page, Integer size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<FollowUpRecord> mp = new Page<>(page, size);
        Page<FollowUpRecord> result = followUpRecordRepository.findByConditions(
                patientRecordId, doctorId, startDate, endDate, mp);
        return new PageImpl<>(result.getRecords(), pageable, result.getTotal());
    }
    
    /**
     * 删除随访记录
     */
    public void delete(Long id) {
        followUpRecordRepository.deleteById(id);
    }
    
    /**
     * 统计随访记录
     */
    @Transactional(readOnly = true)
    public Object getStatistics(Long doctorId, LocalDate startDate, LocalDate endDate) {
        List<FollowUpRecord> records;
        if (doctorId != null || startDate != null || endDate != null) {
            records = followUpRecordRepository.findAll().stream()
                    .filter(r -> doctorId == null || r.getDoctorId().equals(doctorId))
                    .filter(r -> startDate == null || !r.getFollowUpDate().isBefore(startDate))
                    .filter(r -> endDate == null || !r.getFollowUpDate().isAfter(endDate))
                    .toList();
        } else {
            records = followUpRecordRepository.findAll();
        }
        
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("total", records.size());
        stats.put("byMethod", records.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        r -> r.getFollowUpMethod(),
                        java.util.stream.Collectors.counting())));
        stats.put("byResult", records.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        r -> r.getFollowUpResult(),
                        java.util.stream.Collectors.counting())));
        return stats;
    }
}

