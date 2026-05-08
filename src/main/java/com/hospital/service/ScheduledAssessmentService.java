package com.hospital.service;

import com.hospital.domain.entity.PatientRecord;
import com.hospital.mapper.PatientRecordMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 定时健康评估服务
 * 实现定期自动分析患者健康数据，依据医学规则判定风险等级。
 *
 * <p>当前包含两类任务：</p>
 * <ul>
 *   <li>月度全量评估：覆盖所有随访中的患者档案</li>
 *   <li>周度高风险复评：优先复查近30天高风险人群</li>
 * </ul>
 */
@Slf4j
@Service
@Transactional
public class ScheduledAssessmentService {
    
    @Autowired
    private PatientRecordMapper patientRecordRepository;
    
    @Autowired
    private HealthRiskAssessmentService assessmentService;
    
    /**
     * 每月自动评估所有活跃档案的患者
     * 每月1号凌晨2点执行
     */
    @Scheduled(cron = "0 0 2 1 * ?")
    public void monthlyAutoAssessment() {
        log.info("开始执行每月自动健康评估...");
        
        try {
            // 查询所有“随访中”档案：避免对停用/结案患者做无意义评估
            List<PatientRecord> activeRecords = patientRecordRepository.findByRecordStatus(1);
            
            int successCount = 0;
            int failCount = 0;
            
            for (PatientRecord record : activeRecords) {
                try {
                    // 单患者失败不影响整体任务，统计失败数用于运维观测。
                    assessmentService.autoAssess(record.getPatientId(), record.getId());
                    successCount++;
                } catch (Exception e) {
                    log.error("评估患者{}失败", record.getPatientId(), e);
                    failCount++;
                }
            }
            
            log.info("每月自动健康评估完成，成功：{}，失败：{}", successCount, failCount);
        } catch (Exception e) {
            log.error("执行每月自动健康评估失败", e);
        }
    }
    
    /**
     * 每周自动评估高风险患者
     * 每周一凌晨3点执行
     */
    @Scheduled(cron = "0 0 3 ? * MON")
    public void weeklyHighRiskAssessment() {
        log.info("开始执行每周高风险患者评估...");
        
        try {
            // 查询最近评估为高风险的患者
            List<com.hospital.domain.entity.HealthRiskAssessment> highRiskAssessments = 
                    assessmentService.findHighRiskPatients(30);
            
            int successCount = 0;
            int failCount = 0;
            
            for (com.hospital.domain.entity.HealthRiskAssessment assessment : highRiskAssessments) {
                try {
                    // 重新评估高风险患者
                    assessmentService.autoAssess(assessment.getPatientId(), assessment.getPatientRecordId());
                    successCount++;
                } catch (Exception e) {
                    log.error("重新评估高风险患者{}失败", assessment.getPatientId(), e);
                    failCount++;
                }
            }
            
            log.info("每周高风险患者评估完成，成功：{}，失败：{}", successCount, failCount);
        } catch (Exception e) {
            log.error("执行每周高风险患者评估失败", e);
        }
    }
}

