package com.hospital.service;

import com.hospital.domain.entity.HealthIndicator;
import com.hospital.mapper.HealthIndicatorMapper;
import com.hospital.mapper.FollowUpRecordMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 健康指标服务类
 */
@Slf4j
@Service
@Transactional
public class HealthIndicatorService {
    
    @Autowired
    private HealthIndicatorMapper healthIndicatorRepository;
    
    @Autowired
    private FollowUpRecordMapper followUpRecordRepository;
    
    /**
     * 保存健康指标
     */
    public HealthIndicator save(HealthIndicator healthIndicator) {
        // 验证随访记录是否存在
        followUpRecordRepository.findById(healthIndicator.getFollowUpRecordId())
                .orElseThrow(() -> new RuntimeException("随访记录不存在"));
        
        return healthIndicatorRepository.save(healthIndicator);
    }
    
    /**
     * 批量保存健康指标
     */
    public List<HealthIndicator> saveBatch(List<HealthIndicator> indicators) {
        // 验证所有随访记录是否存在
        indicators.forEach(indicator -> {
            followUpRecordRepository.findById(indicator.getFollowUpRecordId())
                    .orElseThrow(() -> new RuntimeException("随访记录不存在"));
        });
        
        return healthIndicatorRepository.saveAll(indicators);
    }
    
    /**
     * 根据随访记录ID查询健康指标
     */
    @Transactional(readOnly = true)
    public List<HealthIndicator> findByFollowUpRecordId(Long followUpRecordId) {
        return healthIndicatorRepository.findByFollowUpRecordId(followUpRecordId);
    }
    
    /**
     * 查询患者最近的健康指标
     */
    @Transactional(readOnly = true)
    public List<HealthIndicator> findLatestByPatientRecordAndType(Long patientRecordId, Integer indicatorType) {
        return healthIndicatorRepository.findLatestByPatientRecordAndType(patientRecordId, indicatorType);
    }
    
    /**
     * 根据ID查询健康指标
     */
    @Transactional(readOnly = true)
    public HealthIndicator findById(Long id) {
        return healthIndicatorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("健康指标不存在"));
    }
    
    /**
     * 更新健康指标
     */
    public HealthIndicator update(HealthIndicator healthIndicator) {
        HealthIndicator existing = healthIndicatorRepository.findById(healthIndicator.getId())
                .orElseThrow(() -> new RuntimeException("健康指标不存在"));
        
        // 更新字段
        if (healthIndicator.getIndicatorType() != null) {
            existing.setIndicatorType(healthIndicator.getIndicatorType());
        }
        if (healthIndicator.getIndicatorName() != null) {
            existing.setIndicatorName(healthIndicator.getIndicatorName());
        }
        if (healthIndicator.getIndicatorValue() != null) {
            existing.setIndicatorValue(healthIndicator.getIndicatorValue());
        }
        if (healthIndicator.getUnit() != null) {
            existing.setUnit(healthIndicator.getUnit());
        }
        if (healthIndicator.getRemark() != null) {
            existing.setRemark(healthIndicator.getRemark());
        }
        
        return healthIndicatorRepository.save(existing);
    }
    
    /**
     * 删除健康指标
     */
    public void delete(Long id) {
        healthIndicatorRepository.deleteById(id);
    }
}

