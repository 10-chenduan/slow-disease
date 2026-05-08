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

import java.time.LocalDate;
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
     * 创建随访计划
     */
    public FollowUpPlan save(FollowUpPlan plan) {
        // 如果未设置下次随访日期，根据开始日期和频率计算
        if (plan.getNextFollowUpDate() == null && plan.getStartDate() != null) {
            plan.setNextFollowUpDate(plan.getStartDate());
        }
        
        return planRepository.save(plan);
    }
    
    /**
     * 更新随访计划
     */
    public FollowUpPlan update(FollowUpPlan plan) {
        FollowUpPlan existing = planRepository.findById(plan.getId())
                .orElseThrow(() -> new RuntimeException("随访计划不存在"));
        
        // 更新字段
        if (plan.getPlanName() != null) existing.setPlanName(plan.getPlanName());
        if (plan.getPlanType() != null) existing.setPlanType(plan.getPlanType());
        if (plan.getFrequency() != null) existing.setFrequency(plan.getFrequency());
        if (plan.getNextFollowUpDate() != null) existing.setNextFollowUpDate(plan.getNextFollowUpDate());
        if (plan.getPlanStatus() != null) existing.setPlanStatus(plan.getPlanStatus());
        if (plan.getDescription() != null) existing.setDescription(plan.getDescription());
        
        return planRepository.save(existing);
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
     * 自动生成随访任务
     * 定时任务：每天凌晨执行，检查需要生成任务的计划
     */
    @Scheduled(cron = "0 0 1 * * ?") // 每天凌晨1点执行
    public void autoGenerateTasks() {
        log.info("开始自动生成随访任务...");
        
        LocalDate today = LocalDate.now();
        List<FollowUpPlan> plans = planRepository.findPlansNeedGenerateTask(today);
        
        for (FollowUpPlan plan : plans) {
            try {
                generateTaskFromPlan(plan);
                // 更新下次随访日期
                plan.setNextFollowUpDate(plan.getNextFollowUpDate().plusDays(plan.getFrequency()));
                planRepository.save(plan);
            } catch (Exception e) {
                log.error("生成随访任务失败，计划ID：{}", plan.getId(), e);
            }
        }
        
        log.info("自动生成随访任务完成，共生成{}个任务", plans.size());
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

