package com.hospital.service;

import com.hospital.domain.entity.FollowUpTask;
import com.hospital.mapper.FollowUpTaskMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 随访任务服务类
 * 实现结构化随访流程：医生发起申请 → 患者审核确认 → 医生执行随访 → 患者评价
 */
@Slf4j
@Service
@Transactional
public class FollowUpTaskService {
    
    @Autowired
    private FollowUpTaskMapper taskRepository;
    
    /**
     * 医生发起随访申请（特别是上门随访）
     */
    public FollowUpTask applyFollowUp(FollowUpTask task) {
        // 如果是上门随访，需要患者审核
        if (task.getTaskType() == 3) { // 3-上门随访
            task.setApplyStatus(1); // 待患者审核
            task.setPatientConfirmStatus(1); // 待确认
        } else {
            // 其他随访方式无需审核
            task.setApplyStatus(4); // 无需审核
        }
        
        return taskRepository.save(task);
    }
    
    /**
     * 患者审核确认随访申请
     */
    public FollowUpTask patientConfirm(Long taskId, boolean confirmed, String reason) {
        FollowUpTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("随访任务不存在"));
        
        if (confirmed) {
            task.setPatientConfirmStatus(2); // 已确认
            task.setApplyStatus(2); // 已通过
            task.setPatientConfirmTime(LocalDateTime.now());
        } else {
            task.setPatientConfirmStatus(3); // 已拒绝
            task.setApplyStatus(3); // 已拒绝
            task.setPatientRejectReason(reason);
            task.setTaskStatus(4); // 已取消
        }
        
        return taskRepository.save(task);
    }
    
    /**
     * 医生执行随访（完成任务）
     */
    public FollowUpTask completeTask(Long taskId, Long followUpRecordId) {
        FollowUpTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("随访任务不存在"));
        
        // 检查是否已通过审核
        if (task.getApplyStatus() != 2 && task.getApplyStatus() != 4) {
            throw new RuntimeException("随访任务尚未通过审核，无法执行");
        }
        
        task.setTaskStatus(3); // 已完成
        task.setFollowUpRecordId(followUpRecordId);
        task.setCompleteTime(LocalDateTime.now());
        
        return taskRepository.save(task);
    }
    
    /**
     * 患者评价随访服务
     */
    public FollowUpTask patientEvaluate(Long taskId, Integer score, String evaluation) {
        FollowUpTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("随访任务不存在"));
        
        if (task.getTaskStatus() != 3) {
            throw new RuntimeException("只有已完成的随访任务才能评价");
        }
        
        task.setEvaluationScore(score);

        // 任务类型=3（上门随访）在患者端被复用为“康复训练任务”。
        // 为避免患者上传的训练照片URL被覆盖，这里把 patientEvaluation 当作 JSON 容器维护 photoUrl + feedback。
        if (task.getTaskType() != null && task.getTaskType() == 3) {
            try {
                com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
                java.util.Map<String, Object> json = new java.util.HashMap<>();

                String existing = task.getPatientEvaluation();
                if (existing != null && !existing.trim().isEmpty()) {
                    String s = existing.trim();
                    if (s.startsWith("{")) {
                        java.util.Map<String, Object> parsed = objectMapper.readValue(
                                s,
                                new com.fasterxml.jackson.core.type.TypeReference<java.util.Map<String, Object>>() {}
                        );
                        if (parsed != null) {
                            json.putAll(parsed);
                        }
                    } else if (!s.isEmpty()) {
                        // 兜底：若历史数据不是 JSON，则按纯字符串当作 photoUrl
                        json.put("photoUrl", s);
                    }
                }

                json.put("feedback", evaluation);
                task.setPatientEvaluation(objectMapper.writeValueAsString(json));
            } catch (Exception e) {
                // 兜底：写入失败也保证评价可用
                task.setPatientEvaluation(evaluation);
            }
        } else {
            task.setPatientEvaluation(evaluation);
        }
        
        return taskRepository.save(task);
    }
    
    /**
     * 根据ID查询
     */
    @Transactional(readOnly = true)
    public FollowUpTask findById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("随访任务不存在"));
    }
    
    /**
     * 查询患者待审核的随访任务
     */
    @Transactional(readOnly = true)
    public List<FollowUpTask> findPendingConfirmByPatientId(Long patientId) {
        return taskRepository.findPendingConfirmByPatientId(patientId);
    }
    
    /**
     * 查询医生需要执行的随访任务
     */
    @Transactional(readOnly = true)
    public List<FollowUpTask> findTasksNeedExecute(Long doctorId) {
        List<FollowUpTask> allTasks = taskRepository.findTasksNeedExecute(LocalDate.now());
        return allTasks.stream()
                .filter(task -> task.getDoctorId().equals(doctorId))
                .toList();
    }
    
    /**
     * 查询患者档案的所有随访任务
     */
    @Transactional(readOnly = true)
    public List<FollowUpTask> findByPatientRecordId(Long patientRecordId) {
        return taskRepository.findByPatientRecordIdOrderByTaskDateDesc(patientRecordId);
    }
    
    /**
     * 更新随访任务
     */
    public FollowUpTask update(FollowUpTask task) {
        FollowUpTask existing = taskRepository.findById(task.getId())
                .orElseThrow(() -> new RuntimeException("随访任务不存在"));
        
        // 更新字段
        if (task.getTaskDate() != null) {
            existing.setTaskDate(task.getTaskDate());
        }
        if (task.getTaskType() != null) {
            existing.setTaskType(task.getTaskType());
        }
        if (task.getTaskStatus() != null) {
            existing.setTaskStatus(task.getTaskStatus());
        }
        if (task.getApplyStatus() != null) {
            existing.setApplyStatus(task.getApplyStatus());
        }
        if (task.getPatientConfirmStatus() != null) {
            existing.setPatientConfirmStatus(task.getPatientConfirmStatus());
        }
        
        return taskRepository.save(existing);
    }
    
    /**
     * 删除随访任务
     */
    public void delete(Long id) {
        FollowUpTask task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("随访任务不存在"));
        
        // 如果任务已完成，不允许删除
        if (task.getTaskStatus() == 3) {
            throw new RuntimeException("已完成的随访任务不能删除");
        }
        
        taskRepository.deleteById(id);
    }
    
    /**
     * 分页查询随访任务
     */
    @Transactional(readOnly = true)
    public org.springframework.data.domain.Page<FollowUpTask> findPage(
            Long patientRecordId, Long doctorId, Integer taskStatus, Integer taskType,
            Integer page, Integer size) {
        org.springframework.data.domain.Pageable pageable = 
                org.springframework.data.domain.PageRequest.of(page - 1, size);
        
        // 由于Repository没有分页查询方法，这里使用内存分页
        List<FollowUpTask> allTasks = taskRepository.findAll();
        
        // 过滤条件
        if (patientRecordId != null) {
            allTasks = allTasks.stream()
                    .filter(t -> t.getPatientRecordId() != null && t.getPatientRecordId().equals(patientRecordId))
                    .toList();
        }
        if (doctorId != null) {
            allTasks = allTasks.stream()
                    .filter(t -> t.getDoctorId() != null && t.getDoctorId().equals(doctorId))
                    .toList();
        }
        if (taskStatus != null) {
            allTasks = allTasks.stream()
                    .filter(t -> t.getTaskStatus() != null && t.getTaskStatus().equals(taskStatus))
                    .toList();
        }
        if (taskType != null) {
            allTasks = allTasks.stream()
                    .filter(t -> t.getTaskType() != null && t.getTaskType().equals(taskType))
                    .toList();
        }
        
        // 按任务日期倒序排序
        allTasks = allTasks.stream()
                .sorted((a, b) -> {
                    if (a.getTaskDate() == null && b.getTaskDate() == null) return 0;
                    if (a.getTaskDate() == null) return 1;
                    if (b.getTaskDate() == null) return -1;
                    return b.getTaskDate().compareTo(a.getTaskDate());
                })
                .toList();
        
        // 内存分页
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), allTasks.size());
        List<FollowUpTask> pageContent = allTasks.subList(start, end);
        
        return new org.springframework.data.domain.PageImpl<>(pageContent, pageable, allTasks.size());
    }
}

