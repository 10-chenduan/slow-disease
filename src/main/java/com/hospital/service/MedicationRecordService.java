package com.hospital.service;

import com.hospital.domain.entity.MedicationRecord;
import com.hospital.mapper.MedicationRecordMapper;
import com.hospital.mapper.FollowUpRecordMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用药记录服务类
 */
@Slf4j
@Service
@Transactional
public class MedicationRecordService {
    
    @Autowired
    private MedicationRecordMapper medicationRecordRepository;
    
    @Autowired
    private FollowUpRecordMapper followUpRecordRepository;
    
    /**
     * 保存用药记录
     */
    public MedicationRecord save(MedicationRecord medicationRecord) {
        // 验证随访记录是否存在
        followUpRecordRepository.findById(medicationRecord.getFollowUpRecordId())
                .orElseThrow(() -> new RuntimeException("随访记录不存在"));
        
        return medicationRecordRepository.save(medicationRecord);
    }
    
    /**
     * 批量保存用药记录
     */
    public List<MedicationRecord> saveBatch(List<MedicationRecord> records) {
        // 验证所有随访记录是否存在
        records.forEach(record -> {
            followUpRecordRepository.findById(record.getFollowUpRecordId())
                    .orElseThrow(() -> new RuntimeException("随访记录不存在"));
        });
        
        return medicationRecordRepository.saveAll(records);
    }
    
    /**
     * 根据ID查询用药记录
     */
    @Transactional(readOnly = true)
    public MedicationRecord findById(Long id) {
        return medicationRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用药记录不存在"));
    }
    
    /**
     * 根据随访记录ID查询用药记录
     */
    @Transactional(readOnly = true)
    public List<MedicationRecord> findByFollowUpRecordId(Long followUpRecordId) {
        return medicationRecordRepository.findByFollowUpRecordId(followUpRecordId);
    }
    
    /**
     * 更新用药记录
     */
    public MedicationRecord update(MedicationRecord medicationRecord) {
        MedicationRecord existing = medicationRecordRepository.findById(medicationRecord.getId())
                .orElseThrow(() -> new RuntimeException("用药记录不存在"));
        
        // 更新字段
        if (medicationRecord.getMedicationName() != null) {
            existing.setMedicationName(medicationRecord.getMedicationName());
        }
        if (medicationRecord.getSpecification() != null) {
            existing.setSpecification(medicationRecord.getSpecification());
        }
        if (medicationRecord.getDosage() != null) {
            existing.setDosage(medicationRecord.getDosage());
        }
        if (medicationRecord.getFrequency() != null) {
            existing.setFrequency(medicationRecord.getFrequency());
        }
        if (medicationRecord.getStartDate() != null) {
            existing.setStartDate(medicationRecord.getStartDate());
        }
        if (medicationRecord.getEndDate() != null) {
            existing.setEndDate(medicationRecord.getEndDate());
        }
        if (medicationRecord.getMedicationStatus() != null) {
            existing.setMedicationStatus(medicationRecord.getMedicationStatus());
        }
        if (medicationRecord.getIsLongTerm() != null) {
            existing.setIsLongTerm(medicationRecord.getIsLongTerm());
        }
        if (medicationRecord.getCompliance() != null) {
            existing.setCompliance(medicationRecord.getCompliance());
        }
        if (medicationRecord.getAdverseReaction() != null) {
            existing.setAdverseReaction(medicationRecord.getAdverseReaction());
        }
        if (medicationRecord.getRemark() != null) {
            existing.setRemark(medicationRecord.getRemark());
        }
        
        return medicationRecordRepository.save(existing);
    }
    
    /**
     * 删除用药记录
     */
    public void delete(Long id) {
        medicationRecordRepository.deleteById(id);
    }
}

