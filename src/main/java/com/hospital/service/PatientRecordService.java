package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.domain.entity.PatientRecord;
import com.hospital.mapper.PatientRecordMapper;
import com.hospital.mapper.PatientMapper;
import com.hospital.mapper.DoctorMapper;
import com.hospital.mapper.DiseaseTypeMapper;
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
 * 患者档案服务类
 */
@Slf4j
@Service
@Transactional
public class PatientRecordService {
    
    @Autowired
    private PatientRecordMapper patientRecordRepository;
    
    @Autowired
    private PatientMapper patientRepository;
    
    @Autowired
    private DoctorMapper doctorRepository;
    
    @Autowired
    private DiseaseTypeMapper diseaseTypeRepository;
    
    /**
     * 创建患者档案
     */
    public PatientRecord save(PatientRecord patientRecord) {
        // 验证患者是否存在
        patientRepository.findById(patientRecord.getPatientId())
                .orElseThrow(() -> new RuntimeException("患者不存在"));
        
        // 验证医生是否存在
        doctorRepository.findById(patientRecord.getDoctorId())
                .orElseThrow(() -> new RuntimeException("医生不存在"));
        
        // 验证疾病类型是否存在
        diseaseTypeRepository.findById(patientRecord.getDiseaseTypeId())
                .orElseThrow(() -> new RuntimeException("疾病类型不存在"));
        
        // 如果未设置下次随访日期，默认设置为确诊后30天
        if (patientRecord.getNextFollowUpDate() == null && patientRecord.getDiagnosisDate() != null) {
            patientRecord.setNextFollowUpDate(patientRecord.getDiagnosisDate().plusDays(30));
        }
        
        // 如果未设置随访频率，默认30天
        if (patientRecord.getFollowUpFrequency() == null) {
            patientRecord.setFollowUpFrequency(30);
        }
        
        return patientRecordRepository.save(patientRecord);
    }
    
    /**
     * 更新患者档案
     */
    public PatientRecord update(PatientRecord patientRecord) {
        PatientRecord existing = patientRecordRepository.findById(patientRecord.getId())
                .orElseThrow(() -> new RuntimeException("患者档案不存在"));
        
        // 更新字段
        if (patientRecord.getDiseaseTypeId() != null) {
            diseaseTypeRepository.findById(patientRecord.getDiseaseTypeId())
                    .orElseThrow(() -> new RuntimeException("疾病类型不存在"));
            existing.setDiseaseTypeId(patientRecord.getDiseaseTypeId());
        }
        if (patientRecord.getDoctorId() != null) {
            doctorRepository.findById(patientRecord.getDoctorId())
                    .orElseThrow(() -> new RuntimeException("医生不存在"));
            existing.setDoctorId(patientRecord.getDoctorId());
        }
        if (patientRecord.getDiagnosisDate() != null) {
            existing.setDiagnosisDate(patientRecord.getDiagnosisDate());
        }
        if (patientRecord.getConditionDescription() != null) {
            existing.setConditionDescription(patientRecord.getConditionDescription());
        }
        if (patientRecord.getInitialSymptoms() != null) {
            existing.setInitialSymptoms(patientRecord.getInitialSymptoms());
        }
        if (patientRecord.getFamilyHistory() != null) {
            existing.setFamilyHistory(patientRecord.getFamilyHistory());
        }
        if (patientRecord.getAllergyHistory() != null) {
            existing.setAllergyHistory(patientRecord.getAllergyHistory());
        }
        if (patientRecord.getRecordStatus() != null) {
            existing.setRecordStatus(patientRecord.getRecordStatus());
        }
        if (patientRecord.getNextFollowUpDate() != null) {
            existing.setNextFollowUpDate(patientRecord.getNextFollowUpDate());
        }
        if (patientRecord.getFollowUpFrequency() != null) {
            existing.setFollowUpFrequency(patientRecord.getFollowUpFrequency());
        }
        if (patientRecord.getRemark() != null) {
            existing.setRemark(patientRecord.getRemark());
        }
        
        return patientRecordRepository.save(existing);
    }
    
    /**
     * 根据ID查询患者档案（带关联实体）
     */
    @Transactional(readOnly = true)
    public PatientRecord findById(Long id) {
        return patientRecordRepository.findByIdWithRelations(id)
                .orElseThrow(() -> new RuntimeException("患者档案不存在"));
    }
    
    /**
     * 根据患者ID查询所有档案
     */
    @Transactional(readOnly = true)
    public List<PatientRecord> findByPatientId(Long patientId) {
        return patientRecordRepository.findByPatientId(patientId);
    }
    
    /**
     * 分页查询患者档案
     */
    @Transactional(readOnly = true)
    public org.springframework.data.domain.Page<PatientRecord> findPage(Long patientId, Long doctorId, Long diseaseTypeId,
                                        Integer recordStatus, Integer page, Integer size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<PatientRecord> mp = new Page<>(page, size);
        Page<PatientRecord> result = patientRecordRepository.findByConditions(
                patientId, doctorId, diseaseTypeId, recordStatus, mp);
        return new PageImpl<>(result.getRecords(), pageable, result.getTotal());
    }
    
    /** 待随访：已到期 + 未来 30 天内计划随访（与演示库 next_follow_up 多为「近日/未来」一致） */
    private static final int NEED_FOLLOW_UP_HORIZON_DAYS = 30;

    /**
     * 查询需要随访的档案
     */
    @Transactional(readOnly = true)
    public List<PatientRecord> findNeedFollowUp() {
        return patientRecordRepository.findNeedFollowUp(LocalDate.now().plusDays(NEED_FOLLOW_UP_HORIZON_DAYS));
    }
    
    /**
     * 更新下次随访日期
     */
    public void updateNextFollowUpDate(Long id, LocalDate nextFollowUpDate) {
        PatientRecord record = patientRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("患者档案不存在"));
        record.setNextFollowUpDate(nextFollowUpDate);
        patientRecordRepository.save(record);
    }
    
    /**
     * 删除患者档案
     */
    public void delete(Long id) {
        PatientRecord record = patientRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("患者档案不存在"));
        
        // 检查是否有关联的随访记录
        // 这里可以添加更严格的检查逻辑，比如检查是否有未完成的随访记录
        
        patientRecordRepository.deleteById(id);
    }
}

