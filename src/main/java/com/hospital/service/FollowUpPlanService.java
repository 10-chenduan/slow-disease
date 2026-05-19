package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.domain.entity.FollowUpPlan;
import com.hospital.domain.entity.FollowUpTask;
import com.hospital.mapper.FollowUpPlanMapper;
import com.hospital.mapper.FollowUpTaskMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

import com.hospital.util.RehabTrainingEvaluationHelper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

/**
 * 随访计划服务类
 * 实现智能化随访计划制定与任务派发
 */
@Slf4j
@Service
@Transactional
public class FollowUpPlanService {
    
    @Autowired
    private FollowUpPlanMapper planRepository;
    
    @Autowired
    private FollowUpTaskMapper taskRepository;
    
    /**
     * 创建随访计划：保存后若开启自动生成且状态启用，立即追赶应生成的任务。
     */
    public FollowUpPlan save(FollowUpPlan plan) {
        if (plan.getNextFollowUpDate() == null && plan.getStartDate() != null) {
            plan.setNextFollowUpDate(plan.getStartDate());
        }

        FollowUpPlan saved = planRepository.save(plan);
        if (saved.getAutoGenerateTask() != null && saved.getAutoGenerateTask() == 1
                && saved.getPlanStatus() != null && saved.getPlanStatus() == 1) {
            catchUpTaskGeneration(saved);
        }
        return saved;
    }

    /**
     * 更新随访计划：若启用了自动生成，立即追赶应生成的任务。
     */
    public FollowUpPlan update(FollowUpPlan plan) {
        FollowUpPlan existing = planRepository.findById(plan.getId())
                .orElseThrow(() -> new RuntimeException("随访计划不存在"));

        if (plan.getPlanName() != null) existing.setPlanName(plan.getPlanName());
        if (plan.getPlanType() != null) existing.setPlanType(plan.getPlanType());
        if (plan.getFrequency() != null) existing.setFrequency(plan.getFrequency());
        if (plan.getNextFollowUpDate() != null) existing.setNextFollowUpDate(plan.getNextFollowUpDate());
        if (plan.getPlanStatus() != null) existing.setPlanStatus(plan.getPlanStatus());
        if (plan.getDescription() != null) existing.setDescription(plan.getDescription());

        FollowUpPlan saved = planRepository.save(existing);
        if (saved.getAutoGenerateTask() != null && saved.getAutoGenerateTask() == 1
                && saved.getPlanStatus() != null && saved.getPlanStatus() == 1) {
            catchUpTaskGeneration(saved);
        }
        return saved;
    }
    
    /**
     * 根据ID查询
     */
    @Transactional(readOnly = true)
    public FollowUpPlan findById(Long id) {
        return planRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("随访计划不存在"));
    }
    
    /**
     * 根据患者档案ID查询
     */
    @Transactional(readOnly = true)
    public List<FollowUpPlan> findByPatientRecordId(Long patientRecordId) {
        return planRepository.findByPatientRecordId(patientRecordId);
    }
    
    /**
     * 自动生成随访任务：每小时执行一次（而不仅限于凌晨1点），避免应用未运行时错过任务生成。
     */
    @Scheduled(cron = "0 30 * * * ?")
    public void autoGenerateTasks() {
        log.info("开始自动检查随访任务...");

        LocalDate today = LocalDate.now();
        List<FollowUpPlan> plans = planRepository.findPlansNeedGenerateTask(today);

        for (FollowUpPlan plan : plans) {
            try {
                catchUpTaskGeneration(plan);
            } catch (Exception e) {
                log.error("生成随访任务失败，计划ID：{}", plan.getId(), e);
            }
        }

        log.info("自动检查随访任务完成，共检查{}个计划", plans.size());
    }

    /**
     * 应用启动后立即追赶所有活跃计划的逾期任务，避免因应用未在凌晨1点运行而错过任务生成。
     */
    @EventListener(ApplicationReadyEvent.class)
    public void startupCatchUp() {
        log.info("应用启动后追赶随访计划任务...");
        autoGenerateTasks();
    }
    
    /**
     * 从计划生成任务
     */
    public FollowUpTask generateTaskFromPlan(FollowUpPlan plan) {
        // 检查计划状态
        if (plan.getPlanStatus() != 1) {
            throw new RuntimeException("只有进行中的计划才能生成任务");
        }
        
        FollowUpTask task = new FollowUpTask();
        task.setFollowUpPlanId(plan.getId());
        task.setPatientRecordId(plan.getPatientRecordId());
        task.setTaskDate(plan.getNextFollowUpDate());
        task.setTaskType(determineTaskType(plan.getPlanType()));
        task.setDoctorId(plan.getDoctorId());
        task.setTaskStatus(1); // 待执行
        task.setPriority(determinePriority(plan.getPlanType()));
        task.setDescription(plan.getDescription());
        
        FollowUpTask savedTask = taskRepository.save(task);
        
        // 更新下次随访日期
        if (plan.getEndDate() == null || plan.getNextFollowUpDate().plusDays(plan.getFrequency()).isBefore(plan.getEndDate()) || 
            plan.getNextFollowUpDate().plusDays(plan.getFrequency()).isEqual(plan.getEndDate())) {
            plan.setNextFollowUpDate(plan.getNextFollowUpDate().plusDays(plan.getFrequency()));
            planRepository.save(plan);
        } else {
            // 计划已到期，标记为已完成
            plan.setPlanStatus(2);
            planRepository.save(plan);
        }
        
        return savedTask;
    }
    
    /**
     * 追赶式推进：对已过去的日期仅推进日期（不生成已逾期的任务），仅当目标日期上传截止时间未过时才生成任务。
     */
    private void catchUpTaskGeneration(FollowUpPlan plan) {
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();
        int skipped = 0;
        while (plan.getPlanStatus() != null && plan.getPlanStatus() == 1
                && plan.getNextFollowUpDate() != null
                && !plan.getNextFollowUpDate().isAfter(today)) {
            LocalDate taskDate = plan.getNextFollowUpDate();
            // 专项检查(康复)与患者端上传时限一致：任务日 12:00；其它随访类型按任务日末刻跳过
            LocalDateTime deadline;
            if (plan.getPlanType() != null && plan.getPlanType() == 3) {
                deadline = RehabTrainingEvaluationHelper.computeRehabPhotoDeadlineForDate(taskDate);
            } else {
                deadline = LocalDateTime.of(taskDate, LocalTime.MAX);
            }
            if (deadline == null || now.isAfter(deadline)) {
                // 该日期截止时间已过，仅推进日期不生成任务，避免生成后立即被逾期调度标记为 status=5
                advancePlanToNextDate(plan);
                skipped++;
                continue;
            }
            generateTaskFromPlan(plan);
            skipped++;
            if (skipped > 365) {
                log.warn("计划 {} 追赶处理超过365次，强制中断", plan.getId());
                break;
            }
        }
        if (skipped > 0) {
            log.info("计划 {} 追赶处理 {} 次，nextFollowUpDate 已推进至 {}", plan.getId(), skipped,
                    plan.getNextFollowUpDate());
        }
    }

    /**
     * 仅将计划推进到下一个随访日期，不生成任务（用于跳过已逾期的历史节点）。
     */
    private void advancePlanToNextDate(FollowUpPlan plan) {
        if (plan.getEndDate() == null
                || plan.getNextFollowUpDate().plusDays(plan.getFrequency()).isBefore(plan.getEndDate())
                || plan.getNextFollowUpDate().plusDays(plan.getFrequency()).isEqual(plan.getEndDate())) {
            plan.setNextFollowUpDate(plan.getNextFollowUpDate().plusDays(plan.getFrequency()));
        } else {
            plan.setPlanStatus(2);
        }
        planRepository.save(plan);
    }

    /**
     * 根据计划类型确定任务类型
     */
    private Integer determineTaskType(Integer planType) {
        // 1-定期随访，2-紧急随访，3-专项检查
        if (planType == 2) {
            return 1; // 紧急随访使用电话随访
        } else if (planType == 3) {
            // 专项检查：在患者端复用为康复训练/上门随访（需要患者上传训练照片）
            return 3; // 专项检查使用上门随访
        } else {
            return 1; // 默认电话随访
        }
    }
    
    /**
     * 根据计划类型确定优先级
     */
    private Integer determinePriority(Integer planType) {
        if (planType == 2) {
            return 4; // 紧急随访
        } else if (planType == 3) {
            return 3; // 专项检查
        } else {
            return 2; // 定期随访
        }
    }
    
    /**
     * 查询所有随访计划
     */
    @Transactional(readOnly = true)
    public List<FollowUpPlan> findAll() {
        return planRepository.findAll();
    }
    
    /**
     * 分页查询随访计划
     */
    @Transactional(readOnly = true)
    public org.springframework.data.domain.Page<FollowUpPlan> findPage(
            Long patientRecordId, Long doctorId, Integer planStatus, Integer planType,
            Integer page, Integer size) {
        org.springframework.data.domain.Pageable pageable =
                org.springframework.data.domain.PageRequest.of(page - 1, size);
        Page<FollowUpPlan> mp = new Page<>(page, size);
        Page<FollowUpPlan> pageResult =
                planRepository.findByConditions(patientRecordId, doctorId, planStatus, planType, mp);
        return new org.springframework.data.domain.PageImpl<>(
                pageResult.getRecords(), pageable, pageResult.getTotal());
    }
    
    /**
     * 删除随访计划
     */
    public void delete(Long id) {
        FollowUpPlan plan = planRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("随访计划不存在"));
        
        // 检查是否有未完成的任务
        List<FollowUpTask> tasks = taskRepository.findByFollowUpPlanIdAndTaskStatusIn(
                plan.getId(), Arrays.asList(1, 2)); // 待执行和执行中
        
        if (!tasks.isEmpty()) {
            throw new RuntimeException("该计划还有未完成的任务，无法删除");
        }
        
        planRepository.deleteById(plan.getId());
    }
    
    /**
     * 统计随访计划
     */
    @Transactional(readOnly = true)
    public Object getStatistics(Long doctorId) {
        List<FollowUpPlan> allPlans = doctorId != null ? 
                planRepository.findByDoctorId(doctorId) : planRepository.findAll();
        
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("total", allPlans.size());
        stats.put("byStatus", allPlans.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        p -> p.getPlanStatus(),
                        java.util.stream.Collectors.counting())));
        stats.put("byType", allPlans.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        p -> p.getPlanType(),
                        java.util.stream.Collectors.counting())));
        
        // 统计即将到期的计划（3天内）
        LocalDate threeDaysLater = LocalDate.now().plusDays(3);
        long upcomingCount = allPlans.stream()
                .filter(p -> p.getPlanStatus() == 1 && 
                            p.getNextFollowUpDate() != null &&
                            !p.getNextFollowUpDate().isAfter(threeDaysLater) &&
                            !p.getNextFollowUpDate().isBefore(LocalDate.now()))
                .count();
        stats.put("upcomingCount", upcomingCount);
        
        // 统计已逾期的计划
        LocalDate today = LocalDate.now();
        long overdueCount = allPlans.stream()
                .filter(p -> p.getPlanStatus() == 1 && 
                            p.getNextFollowUpDate() != null &&
                            p.getNextFollowUpDate().isBefore(today))
                .count();
        stats.put("overdueCount", overdueCount);
        
        return stats;
    }
    
    /**
     * 批量更新计划状态
     */
    public void batchUpdateStatus(List<Long> planIds, Integer status) {
        for (Long id : planIds) {
            FollowUpPlan plan = planRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("随访计划不存在，ID: " + id));
            plan.setPlanStatus(status);
            planRepository.save(plan);
        }
    }
    
    /**
     * 批量删除计划
     */
    public void batchDelete(List<Long> planIds) {
        for (Long id : planIds) {
            delete(id);
        }
    }
}

