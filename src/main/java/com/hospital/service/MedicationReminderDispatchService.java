package com.hospital.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hospital.domain.entity.MedicationReminderInstance;
import com.hospital.domain.entity.MedicationReminderRule;
import com.hospital.mapper.HealthRiskAssessmentMapper;
import com.hospital.mapper.MedicationReminderInstanceMapper;
import com.hospital.mapper.MedicationReminderRuleMapper;
import com.hospital.mapper.PatientGroupMemberMapper;
import com.hospital.mapper.PatientRecordMapper;
import com.hospital.mapper.PatientMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.support.CronSequenceGenerator;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 调度引擎：按规则 cron 生成提醒实例，并根据逾期策略多次提醒
 */
@Slf4j
@Service
public class MedicationReminderDispatchService {

    @Autowired
    private MedicationReminderRuleMapper ruleRepository;

    @Autowired
    private MedicationReminderInstanceMapper instanceRepository;

    @Autowired
    private PatientRecordMapper patientRecordRepository;

    @Autowired
    private PatientGroupMemberMapper patientGroupMemberRepository;

    @Autowired
    private PatientMapper patientRepository;

    @Autowired
    private HealthRiskAssessmentMapper healthRiskAssessmentRepository;

    /**
     * 应用启动后立即为所有活跃规则下发首批提醒实例，避免已存在的规则等待 cron 触发。
     */
    @EventListener(ApplicationReadyEvent.class)
    public void startupDispatch() {
        log.info("应用启动后立即下发所有活跃用药提醒规则...");
        List<MedicationReminderRule> activeRules = ruleRepository.findByStatus(1);
        for (MedicationReminderRule rule : activeRules) {
            try {
                dispatchRuleNow(rule);
            } catch (Exception e) {
                log.error("启动下发规则 {} 失败", rule.getId(), e);
            }
        }
    }

    // 每分钟轮询一次（原型实现：不做动态cron注册）
    @Scheduled(fixedDelay = 60_000)
    public void dispatch() {
        try {
            LocalDateTime now = LocalDateTime.now();
            dispatchDueRules(now);
            dispatchOverdueInstances(now);
            closeMedicationReminderTimeouts(now);
        } catch (Exception e) {
            log.error("用药提醒调度失败", e);
        }
    }

    private void dispatchDueRules(LocalDateTime now) {
        List<MedicationReminderRule> activeRules = ruleRepository.findByStatus(1);

        for (MedicationReminderRule rule : activeRules) {
            if (!isRuleInDateRange(rule, now.toLocalDate())) {
                continue;
            }
            String cron = Objects.requireNonNull(rule.getCronExpression(), "cronExpression");
            if (rule.getNextFireTime() == null) {
                // 理论上会在创建时初始化，这里做个兜底
                rule.setNextFireTime(computeNextFireTime(cron, now.minusMinutes(1)));
                ruleRepository.save(rule);
            }

            LocalDateTime nextFire = rule.getNextFireTime();
            CronSequenceGenerator generator = new CronSequenceGenerator(cron);

            // 若 nextFire 已经落后（系统重启/时钟漂移），允许补偿生成
            while (nextFire != null && !nextFire.isAfter(now)) {
                LocalDateTime dueTime = nextFire;
                List<Long> patientIds = resolveEligiblePatients(rule);

                for (Long patientId : patientIds) {
                    Long pid = Objects.requireNonNull(patientId);
                    MedicationReminderInstance inst = new MedicationReminderInstance();
                    inst.setRuleId(rule.getId());
                    inst.setPatientId(pid);
                    inst.setCycleId(UUID.randomUUID().toString());
                    inst.setAttemptIndex(1);
                    inst.setDueTime(dueTime);
                    inst.setSentTime(now);
                    inst.setRemindStatus(1);
                    inst.setTakenResult(null);
                    inst.setPatientSubmitTime(null);

                    instanceRepository.save(inst);
                }

                // 推进 nextFireTime
                Date next = Objects.requireNonNull(
                        generator.next(Date.from(dueTime.atZone(ZoneId.systemDefault()).toInstant()))
                );
                nextFire = LocalDateTime.ofInstant(next.toInstant(), ZoneId.systemDefault());
                rule.setNextFireTime(nextFire);
                ruleRepository.save(rule);
            }
        }
    }

    /**
     * 每条用药提醒自 {@link MedicationReminderInstance#getDueTime() 应提醒时间} 起 2 小时内须完成“确认已服用”回传；
     * 超时未反馈则记为预期未完成（{@code remind_status=3}），不可再更改。
     */
    private void closeMedicationReminderTimeouts(LocalDateTime now) {
        LocalDateTime cutoff = now.minusHours(2);
        List<MedicationReminderInstance> timedOut = instanceRepository.selectList(
                Wrappers.<MedicationReminderInstance>lambdaQuery()
                        .eq(MedicationReminderInstance::getRemindStatus, 1)
                        .isNull(MedicationReminderInstance::getPatientSubmitTime)
                        .isNotNull(MedicationReminderInstance::getDueTime)
                        .lt(MedicationReminderInstance::getDueTime, cutoff));
        for (MedicationReminderInstance inst : timedOut) {
            inst.setRemindStatus(3);
            inst.setUpdateTime(now);
            instanceRepository.updateById(inst);
        }
    }

    private void dispatchOverdueInstances(LocalDateTime now) {
        // remindStatus=1 表示仍在等待回传/仍可触发下一次提醒
        List<MedicationReminderInstance> openInstances = instanceRepository.findByRemindStatus(1);

        for (MedicationReminderInstance inst : openInstances) {
            MedicationReminderRule rule = ruleRepository.findById(inst.getRuleId()).orElse(null);
            if (rule == null || rule.getStatus() == null || rule.getStatus() != 1) {
                continue;
            }

            if (inst.getAttemptIndex() == null || inst.getAttemptIndex() >= rule.getMaxRepeatCount()) {
                continue;
            }
            if (inst.getSentTime() == null) {
                continue;
            }

            LocalDateTime nextEligibleTime = inst.getSentTime().plusMinutes(
                    rule.getRepeatIntervalMinutes() == null ? 30 : rule.getRepeatIntervalMinutes()
            );

            if (now.isBefore(nextEligibleTime)) {
                continue;
            }

            int nextAttempt = inst.getAttemptIndex() + 1;
            boolean existsNextOpen = instanceRepository.existsByCycleIdAndAttemptIndexAndRemindStatus(
                    Objects.requireNonNull(inst.getCycleId()), nextAttempt, 1
            );
            if (existsNextOpen) {
                continue;
            }

            MedicationReminderInstance next = new MedicationReminderInstance();
            next.setRuleId(inst.getRuleId());
            next.setPatientId(inst.getPatientId());
            next.setCycleId(Objects.requireNonNull(inst.getCycleId()));
            next.setAttemptIndex(nextAttempt);
            next.setDueTime(inst.getDueTime());
            next.setSentTime(now);
            next.setRemindStatus(1);
            next.setTakenResult(null);
            next.setPatientSubmitTime(null);

            instanceRepository.save(next);
        }
    }

    /**
     * 规则创建/更新时立即生成首批提醒实例，无需等待 cron 轮询。
     * 不影响规则的 nextFireTime（下一次 cron 触发时间）。
     * 若患者今日已有该规则实例则跳过，避免重复。
     */
    public void dispatchRuleNow(MedicationReminderRule rule) {
        LocalDateTime now = LocalDateTime.now();
        if (rule.getStatus() == null || rule.getStatus() != 1) {
            return;
        }
        if (!isRuleInDateRange(rule, now.toLocalDate())) {
            return;
        }
        LocalDateTime todayStart = now.toLocalDate().atStartOfDay();
        List<Long> patientIds = resolveEligiblePatients(rule);
        for (Long patientId : patientIds) {
            boolean existsToday = instanceRepository.exists(
                    Wrappers.<MedicationReminderInstance>lambdaQuery()
                            .eq(MedicationReminderInstance::getRuleId, rule.getId())
                            .eq(MedicationReminderInstance::getPatientId, patientId)
                            .ge(MedicationReminderInstance::getCreateTime, todayStart));
            if (existsToday) {
                continue;
            }
            MedicationReminderInstance inst = new MedicationReminderInstance();
            inst.setRuleId(rule.getId());
            inst.setPatientId(patientId);
            inst.setCycleId(UUID.randomUUID().toString());
            inst.setAttemptIndex(1);
            inst.setDueTime(now);
            inst.setSentTime(now);
            inst.setRemindStatus(1);
            inst.setTakenResult(null);
            inst.setPatientSubmitTime(null);
            instanceRepository.save(inst);
        }
        log.info("规则 {} 立即下发完成，覆盖 {} 名患者", rule.getId(), patientIds.size());
    }

    private boolean isRuleInDateRange(MedicationReminderRule rule, LocalDate date) {
        if (rule.getStartDate() != null && date.isBefore(rule.getStartDate())) {
            return false;
        }
        return rule.getEndDate() == null || !date.isAfter(rule.getEndDate());
    }

    private LocalDateTime computeNextFireTime(String cronExpression, LocalDateTime afterTime) {
        String cron = Objects.requireNonNull(cronExpression, "cronExpression");
        CronSequenceGenerator generator = new CronSequenceGenerator(cron);
        Date next = Objects.requireNonNull(
                generator.next(Date.from(afterTime.atZone(ZoneId.systemDefault()).toInstant()))
        );
        return LocalDateTime.ofInstant(next.toInstant(), ZoneId.systemDefault());
    }

    private List<Long> resolveEligiblePatients(MedicationReminderRule rule) {
        Set<Long> patientIds;
        if (rule.getPatientGroupId() != null) {
            patientIds = patientGroupMemberRepository.findByGroupIdOrderByJoinTimeDesc(rule.getPatientGroupId())
                    .stream()
                    .map(pgm -> pgm.getPatientId())
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
        } else {
            // 按病种/档案状态筛选候选患者
            com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.hospital.domain.entity.PatientRecord> mp =
                    new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1, 10_000);
            var page = patientRecordRepository.findByConditions(
                    null,
                    null,
                    rule.getDiseaseTypeId(),
                    1,
                    mp
            );
            patientIds = page.getRecords()
                    .stream()
                    .map(pr -> pr.getPatientId())
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
        }

        if (patientIds.isEmpty()) {
            return List.of();
        }

        // 年龄过滤
        if (rule.getMinAge() != null || rule.getMaxAge() != null) {
            Map<Long, com.hospital.domain.entity.Patient> patientMap = patientRepository.findAllById(patientIds)
                    .stream()
                    .collect(Collectors.toMap(com.hospital.domain.entity.Patient::getId, p -> p));

            patientIds = patientIds.stream()
                    .filter(pid -> {
                        var p = patientMap.get(pid);
                        if (p == null || p.getAge() == null) {
                            return false;
                        }
                        if (rule.getMinAge() != null && p.getAge() < rule.getMinAge()) {
                            return false;
                        }
                        return rule.getMaxAge() == null || p.getAge() <= rule.getMaxAge();
                    })
                    .collect(Collectors.toSet());
        }

        // 风险等级过滤（取最新评估）：数值越大风险越高（与种子数据 1低/2中/3高 一致）。
        // 规则要求的等级视为「最低门槛」：患者等级≥门槛即匹配；无评估记录则不拦截，避免演示/初诊患者永远收不到提醒。
        if (rule.getRiskLevel() != null) {
            int ruleLv = rule.getRiskLevel();
            Set<Long> filtered = new HashSet<>();
            for (Long pid : patientIds) {
                List<com.hospital.domain.entity.HealthRiskAssessment> list =
                        healthRiskAssessmentRepository.findLatestByPatientId(pid);
                com.hospital.domain.entity.HealthRiskAssessment latest = list == null || list.isEmpty() ? null : list.get(0);
                if (latest == null || latest.getOverallRiskLevel() == null) {
                    filtered.add(pid);
                    continue;
                }
                int patientLv = latest.getOverallRiskLevel();
                if (patientLv >= ruleLv) {
                    filtered.add(pid);
                }
            }
            patientIds = filtered;
        }

        return patientIds.stream().toList();
    }
}

