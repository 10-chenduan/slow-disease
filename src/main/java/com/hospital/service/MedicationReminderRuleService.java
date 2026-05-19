package com.hospital.service;

import com.hospital.domain.entity.MedicationReminderRule;
import com.hospital.mapper.MedicationReminderRuleMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.support.CronSequenceGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

/**
 * 医护端：用药提醒规则管理
 */
@Slf4j
@Service
@Transactional
public class MedicationReminderRuleService {

    @Autowired
    private MedicationReminderRuleMapper ruleRepository;

    @Autowired
    private MedicationReminderDispatchService dispatchService;

    public MedicationReminderRule create(MedicationReminderRule rule) {
        normalizeAndInit(rule);
        MedicationReminderRule saved = ruleRepository.save(rule);
        dispatchService.dispatchRuleNow(saved);
        return saved;
    }

    public MedicationReminderRule update(MedicationReminderRule rule) {
        MedicationReminderRule existing = ruleRepository.findById(rule.getId())
                .orElseThrow(() -> new RuntimeException("用药提醒规则不存在"));

        // 允许更新的字段（以便配置规则）
        existing.setRuleName(rule.getRuleName());
        existing.setCronExpression(rule.getCronExpression());
        existing.setMedicationName(rule.getMedicationName());
        existing.setDosage(rule.getDosage());

        existing.setDiseaseTypeId(rule.getDiseaseTypeId());
        existing.setMinAge(rule.getMinAge());
        existing.setMaxAge(rule.getMaxAge());
        existing.setRiskLevel(rule.getRiskLevel());
        existing.setPatientGroupId(rule.getPatientGroupId());

        existing.setRepeatIntervalMinutes(rule.getRepeatIntervalMinutes());
        existing.setMaxRepeatCount(rule.getMaxRepeatCount());

        existing.setStatus(rule.getStatus());
        existing.setStartDate(rule.getStartDate());
        existing.setEndDate(rule.getEndDate());

        // 更新后重置 nextFireTime（确保配置生效）
        existing.setNextFireTime(null);
        normalizeAndInit(existing);
        MedicationReminderRule saved = ruleRepository.save(existing);
        dispatchService.dispatchRuleNow(saved);
        return saved;
    }

    @Transactional(readOnly = true)
    public MedicationReminderRule findById(Long id) {
        return ruleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用药提醒规则不存在"));
    }

    @Transactional(readOnly = true)
    public List<MedicationReminderRule> findAll() {
        return ruleRepository.findAll();
    }

    public void delete(Long id) {
        MedicationReminderRule existing = ruleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用药提醒规则不存在"));
        ruleRepository.delete(existing);
    }

    /**
     * 计算并初始化 nextFireTime。
     * 规则的 first nextFireTime 使用 max(now, startDate) 作为起点。
     */
    private void normalizeAndInit(MedicationReminderRule rule) {
        if (rule.getStatus() == null) {
            rule.setStatus(1);
        }
        if (rule.getRepeatIntervalMinutes() == null) {
            rule.setRepeatIntervalMinutes(30);
        }
        if (rule.getMaxRepeatCount() == null) {
            rule.setMaxRepeatCount(3);
        }
        LocalDate startDate = rule.getStartDate() == null ? LocalDate.now() : rule.getStartDate();
        rule.setStartDate(startDate);

        if (rule.getNextFireTime() == null) {
            LocalDateTime base = LocalDateTime.now();
            LocalDateTime startAt = LocalDateTime.of(startDate, java.time.LocalTime.MIDNIGHT);
            if (base.isBefore(startAt)) {
                base = startAt;
            }
            String cron = java.util.Objects.requireNonNull(rule.getCronExpression(), "cronExpression");
            rule.setNextFireTime(computeNext(cron, base));
        }
    }

    private LocalDateTime computeNext(String cronExpression, LocalDateTime afterTime) {
        try {
            String cron = java.util.Objects.requireNonNull(cronExpression, "cronExpression");
            CronSequenceGenerator generator = new CronSequenceGenerator(cron);
            Date next = java.util.Objects.requireNonNull(
                    generator.next(Date.from(afterTime.atZone(ZoneId.systemDefault()).toInstant()))
            );
            return LocalDateTime.ofInstant(next.toInstant(), ZoneId.systemDefault());
        } catch (Exception e) {
            log.error("Cron表达式解析失败：{}", cronExpression, e);
            throw new RuntimeException("Cron表达式格式错误");
        }
    }
}

