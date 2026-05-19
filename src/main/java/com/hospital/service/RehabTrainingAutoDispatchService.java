package com.hospital.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hospital.domain.entity.DiseaseType;
import com.hospital.domain.entity.FollowUpPlan;
import com.hospital.domain.entity.FollowUpTask;
import com.hospital.domain.entity.PatientRecord;
import com.hospital.mapper.DiseaseTypeMapper;
import com.hospital.mapper.FollowUpPlanMapper;
import com.hospital.mapper.FollowUpTaskMapper;
import com.hospital.mapper.PatientRecordMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * 系统按日自动为每位「随访中」档案下发康复训练任务（task_type=3），无需医护端单独配置规则。
 * <p>
 * 与用药提醒类似：应用启动即检查 + 定时轮询，保证新自然日任务尽快落库；患者端弹窗仍依赖既有
 * {@code /patient/rehab-training-tasks/today-reminder} 与前端逻辑。
 * </p>
 */
@Slf4j
@Service
public class RehabTrainingAutoDispatchService {

    /** 与医护端手工计划区分，管理端列表可见但不可通过本常量绕过任务去重逻辑 */
    public static final String SYSTEM_REHAB_PLAN_NAME = "[系统]日更康复训练";

    private final PatientRecordMapper patientRecordMapper;
    private final FollowUpPlanMapper followUpPlanMapper;
    private final FollowUpTaskMapper followUpTaskMapper;
    private final DiseaseTypeMapper diseaseTypeMapper;

    public RehabTrainingAutoDispatchService(
            PatientRecordMapper patientRecordMapper,
            FollowUpPlanMapper followUpPlanMapper,
            FollowUpTaskMapper followUpTaskMapper,
            DiseaseTypeMapper diseaseTypeMapper) {
        this.patientRecordMapper = patientRecordMapper;
        this.followUpPlanMapper = followUpPlanMapper;
        this.followUpTaskMapper = followUpTaskMapper;
        this.diseaseTypeMapper = diseaseTypeMapper;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void startupDispatch() {
        log.info("应用启动：检查系统日更康复训练任务...");
        dispatchDailyRehabTasks();
    }

    /** 与用药调度同频，便于冷启动后尽快补齐当日任务 */
    @Scheduled(fixedDelay = 60_000)
    public void scheduledDispatch() {
        dispatchDailyRehabTasks();
    }

    public void dispatchDailyRehabTasks() {
        synchronized (this) {
            doDispatchDailyRehabTasks();
        }
    }

    private void doDispatchDailyRehabTasks() {
        LocalDate today = LocalDate.now();
        List<PatientRecord> records = patientRecordMapper.selectList(
                Wrappers.<PatientRecord>lambdaQuery().eq(PatientRecord::getRecordStatus, 1));
        int created = 0;
        for (PatientRecord record : records) {
            try {
                if (record.getDoctorId() == null) {
                    log.warn("跳过康复自动下发：档案 {} 无责任医生", record.getId());
                    continue;
                }
                if (hasRehabTaskOnDate(record.getId(), today)) {
                    continue;
                }
                FollowUpPlan plan = findOrCreateSystemRehabPlan(record, today);
                createSystemRehabTask(record, plan, today);
                created++;
            } catch (Exception e) {
                log.error("系统康复任务下发失败，patientRecordId={}", record.getId(), e);
            }
        }
        if (created > 0) {
            log.info("系统康复训练任务：日期 {} 本次新建 {} 条", today, created);
        }
    }


    private boolean hasRehabTaskOnDate(Long patientRecordId, LocalDate date) {
        long cnt = followUpTaskMapper.selectCount(
                Wrappers.<FollowUpTask>lambdaQuery()
                        .eq(FollowUpTask::getPatientRecordId, patientRecordId)
                        .eq(FollowUpTask::getTaskType, 3)
                        .eq(FollowUpTask::getTaskDate, date)
                        .ne(FollowUpTask::getTaskStatus, 4));
        return cnt > 0;
    }

    private FollowUpPlan findOrCreateSystemRehabPlan(PatientRecord record, LocalDate today) {
        List<FollowUpPlan> existing = followUpPlanMapper.selectList(
                Wrappers.<FollowUpPlan>lambdaQuery()
                        .eq(FollowUpPlan::getPatientRecordId, record.getId())
                        .eq(FollowUpPlan::getPlanName, SYSTEM_REHAB_PLAN_NAME)
                        .last("LIMIT 1"));
        if (existing != null && !existing.isEmpty()) {
            FollowUpPlan p = existing.get(0);
            if (p.getPlanStatus() == null || p.getPlanStatus() != 1) {
                p.setPlanStatus(1);
                followUpPlanMapper.updateById(p);
            }
            return p;
        }
        FollowUpPlan plan = new FollowUpPlan();
        plan.setPatientRecordId(record.getId());
        plan.setPlanName(SYSTEM_REHAB_PLAN_NAME);
        plan.setPlanType(3);
        plan.setStartDate(today);
        plan.setEndDate(null);
        plan.setFrequency(1);
        plan.setCronExpression(null);
        plan.setNextFollowUpDate(today);
        plan.setDoctorId(record.getDoctorId());
        plan.setPlanStatus(1);
        plan.setAutoGenerateTask(0);
        plan.setDescription("系统自动维护：每日一条康复训练任务，不参与计划频率自动生成，避免重复派发。");
        followUpPlanMapper.insert(plan);
        return plan;
    }

    private void createSystemRehabTask(PatientRecord record, FollowUpPlan plan, LocalDate today) {
        FollowUpTask task = new FollowUpTask();
        task.setFollowUpPlanId(plan.getId());
        task.setPatientRecordId(record.getId());
        task.setTaskDate(today);
        task.setTaskType(3);
        task.setDoctorId(record.getDoctorId());
        task.setTaskStatus(1);
        task.setPriority(3);
        task.setDescription(buildTaskDescription(record));
        task.setApplyStatus(4);
        followUpTaskMapper.insert(task);
    }

    private String buildTaskDescription(PatientRecord record) {
        if (record.getDiseaseTypeId() != null) {
            DiseaseType dt = diseaseTypeMapper.selectById(record.getDiseaseTypeId());
            if (dt != null && dt.getDiseaseName() != null && !dt.getDiseaseName().isBlank()) {
                return String.format("【系统日更】%s 康复训练：请完成当日训练并在 12 小时内上传照片。", dt.getDiseaseName());
            }
        }
        return "【系统日更】居家康复训练：请完成当日训练并在 12 小时内上传训练照片。";
    }
}
