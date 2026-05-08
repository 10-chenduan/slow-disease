package com.hospital.controller.admin;

import com.hospital.common.response.Result;
import com.hospital.common.security.ApiScopeHelper;
import com.hospital.domain.entity.FollowUpPlan;

import jakarta.servlet.http.HttpServletRequest;
import com.hospital.domain.entity.FollowUpTask;
import com.hospital.service.FollowUpPlanService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理端或患者端 REST 接口：FollowUpPlanController。详情见 Swagger 与路径注解。
 */

@Slf4j
@RestController
@RequestMapping("/admin/follow-up-plan")
@Tag(name = "随访计划管理", description = "管理端随访计划接口")
@SecurityRequirement(name = "JWT令牌")
public class FollowUpPlanController {
    
    @Autowired
    private FollowUpPlanService planService;
    
    /** 新增随访计划。 */
    @PostMapping
    public Result<FollowUpPlan> save(@RequestBody FollowUpPlan plan) {
        return Result.success(planService.save(plan));
    }

    /** 更新随访计划。 */
    @PutMapping
    public Result<FollowUpPlan> update(@RequestBody FollowUpPlan plan) {
        return Result.success(planService.update(plan));
    }

    /** 按ID查询随访计划。 */
    @GetMapping("/{id}")
    public Result<FollowUpPlan> findById(@PathVariable Long id) {
        return Result.success(planService.findById(id));
    }

    /** 查询某患者档案下的全部随访计划。 */
    @GetMapping("/patient-record/{patientRecordId}")
    public Result<List<FollowUpPlan>> findByPatientRecordId(@PathVariable Long patientRecordId) {
        return Result.success(planService.findByPatientRecordId(patientRecordId));
    }

    /** 按计划ID手动生成一次随访任务。 */
    @PostMapping("/{planId}/generate-task")
    public Result<FollowUpTask> generateTask(@PathVariable Long planId) {
        FollowUpPlan plan = planService.findById(planId);
        return Result.success(planService.generateTaskFromPlan(plan));
    }

    /** 查询全部随访计划。 */
    @GetMapping("/list")
    public Result<List<FollowUpPlan>> findAll() {
        return Result.success(planService.findAll());
    }

    /** 条件分页查询随访计划。 */
    @GetMapping("/page")
    public Result<org.springframework.data.domain.Page<FollowUpPlan>> findPage(
            HttpServletRequest request,
            @RequestParam(required = false) Long patientRecordId,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) Integer planStatus,
            @RequestParam(required = false) Integer planType,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long scoped = ApiScopeHelper.resolveDoctorScopeFilter(request, doctorId);
        return Result.success(planService.findPage(patientRecordId, scoped, planStatus, planType, page, size));
    }

    /** 更新随访计划状态。 */
    @PutMapping("/{planId}/status")
    public Result<FollowUpPlan> updateStatus(
            @PathVariable Long planId,
            @RequestParam Integer status) {
        FollowUpPlan plan = planService.findById(planId);
        plan.setPlanStatus(status);
        return Result.success(planService.update(plan));
    }

    /** 删除随访计划。 */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        planService.delete(id);
        return Result.success("删除成功", null);
    }

    /** 统计随访计划指标。 */
    @GetMapping("/statistics")
    public Result<Object> getStatistics(HttpServletRequest request,
                                        @RequestParam(required = false) Long doctorId) {
        Long scoped = ApiScopeHelper.resolveDoctorScopeFilter(request, doctorId);
        return Result.success(planService.getStatistics(scoped));
    }

    /** 批量更新计划状态。 */
    @PutMapping("/batch/status")
    public Result<String> batchUpdateStatus(
            @RequestBody List<Long> planIds,
            @RequestParam Integer status) {
        planService.batchUpdateStatus(planIds, status);
        return Result.success("批量更新成功", null);
    }

    /** 批量删除随访计划。 */
    @DeleteMapping("/batch")
    public Result<String> batchDelete(@RequestBody List<Long> planIds) {
        planService.batchDelete(planIds);
        return Result.success("批量删除成功", null);
    }
}

