package com.hospital.controller.admin;

import com.hospital.common.response.Result;
import com.hospital.common.security.ApiScopeHelper;
import com.hospital.domain.entity.FollowUpTask;
import com.hospital.service.FollowUpTaskService;

import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理端随访任务控制器
 */
@Slf4j
@RestController
@RequestMapping("/admin/follow-up-task")
@Tag(name = "随访任务管理", description = "管理端随访任务接口")
@SecurityRequirement(name = "JWT令牌")
public class FollowUpTaskController {
    
    @Autowired
    private FollowUpTaskService taskService;
    
    /** 医生发起随访任务申请。 */
    @Operation(summary = "医生发起随访申请")
    @PostMapping("/apply")
    public Result<FollowUpTask> applyFollowUp(
            HttpServletRequest request,
            @Parameter(description = "随访任务信息", required = true) @RequestBody FollowUpTask task) {
        if (Integer.valueOf(2).equals(ApiScopeHelper.userType(request))) {
            Long self = ApiScopeHelper.scopedDoctorBizPk(request);
            if (self != null) {
                task.setDoctorId(self);
            }
        }
        return Result.success(taskService.applyFollowUp(task));
    }
    
    /** 完成随访任务并关联随访记录。 */
    @Operation(summary = "完成随访任务")
    @PostMapping("/{taskId}/complete")
    public Result<FollowUpTask> completeTask(
            @Parameter(description = "任务ID", required = true, example = "1") @PathVariable Long taskId,
            @Parameter(description = "随访记录ID", required = true, example = "1") @RequestParam Long followUpRecordId) {
        return Result.success(taskService.completeTask(taskId, followUpRecordId));
    }
    
    /** 查询医生待执行任务列表。 */
    @Operation(summary = "查询医生待执行任务")
    @GetMapping("/doctor/{doctorId}/need-execute")
    public Result<List<FollowUpTask>> getTasksNeedExecute(
            HttpServletRequest request,
            @Parameter(description = "医生ID", required = true, example = "1") @PathVariable Long doctorId) {
        if (ApiScopeHelper.deniesDoctorPath(request, doctorId)) {
            return Result.forbidden("无权查看其他医生的待办任务");
        }
        return Result.success(taskService.findTasksNeedExecute(doctorId));
    }
    
    /** 按ID查询任务详情。 */
    @Operation(summary = "根据ID查询随访任务")
    @GetMapping("/{id}")
    public Result<FollowUpTask> findById(
            @Parameter(description = "任务ID", required = true, example = "1") @PathVariable Long id) {
        return Result.success(taskService.findById(id));
    }
    
    /** 更新随访任务。 */
    @Operation(summary = "更新随访任务")
    @PutMapping
    public Result<FollowUpTask> update(
            @Parameter(description = "随访任务信息", required = true) @RequestBody FollowUpTask task) {
        return Result.success(taskService.update(task));
    }
    
    /** 删除随访任务。 */
    @Operation(summary = "删除随访任务")
    @DeleteMapping("/{id}")
    public Result<String> delete(
            @Parameter(description = "任务ID", required = true, example = "1") @PathVariable Long id) {
        taskService.delete(id);
        return Result.success("删除成功");
    }
    
    /** 条件分页查询随访任务。 */
    @Operation(summary = "分页查询随访任务")
    @GetMapping("/page")
    public Result<org.springframework.data.domain.Page<FollowUpTask>> findPage(
            HttpServletRequest request,
            @RequestParam(required = false) Long patientRecordId,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) Integer taskStatus,
            @RequestParam(required = false) Integer taskType,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long scoped = ApiScopeHelper.resolveDoctorScopeFilter(request, doctorId);
        return Result.success(taskService.findPage(patientRecordId, scoped, taskStatus, taskType, page, size));
    }
}

