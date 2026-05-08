package com.hospital.controller.patient;

import com.hospital.common.response.Result;
import com.hospital.common.security.ApiScopeHelper;
import com.hospital.domain.dto.MedicationReminderInstanceDTO;
import com.hospital.domain.entity.MedicationReminderInstance;
import com.hospital.domain.dto.MedicationReminderSubmitDTO;
import com.hospital.service.MedicationReminderInstanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

import com.hospital.mapper.MedicationReminderInstanceMapper;

import java.util.List;

/**
 * 管理端或患者端 REST 接口：PatientMedicationReminderController。详情见 Swagger 与路径注解。
 */

@Slf4j
@RestController
@RequestMapping("/patient/medication-reminder")
@Tag(name = "患者用药提醒", description = "患者端用药提醒实例（规则->调度->回传）")
@SecurityRequirement(name = "JWT令牌")
public class PatientMedicationReminderController {

    @Autowired
    private MedicationReminderInstanceService instanceService;

    @Autowired
    private MedicationReminderInstanceMapper medicationReminderInstanceMapper;

    /** 查询患者当前待处理提醒实例。 */
    @Operation(summary = "查询患者打开的提醒实例", description = "返回当前仍等待回传的用药提醒实例列表（包含逾期多次提醒）")
    @GetMapping("/instances/open")
    public Result<List<MedicationReminderInstanceDTO>> findOpenInstances(
            HttpServletRequest request,
            @Parameter(description = "患者ID", required = true, example = "1") @RequestParam Long patientId) {
        Result<?> g = ApiScopeHelper.requirePatientCaller(request);
        if (g != null) {
            return Result.propagate(g);
        }
        if (!ApiScopeHelper.assertPatientMatches(request, patientId)) {
            return Result.forbidden("无权访问");
        }
        return Result.success(instanceService.findOpenInstancesByPatientId(patientId));
    }

    /** 查询患者历史提醒实例。 */
    @Operation(summary = "查询患者提醒历史", description = "返回患者最近的用药提醒历史记录（含已确认/未服药等状态）")
    @GetMapping("/instances/history")
    public Result<List<MedicationReminderInstanceDTO>> findHistoryInstances(
            HttpServletRequest request,
            @Parameter(description = "患者ID", required = true, example = "1") @RequestParam Long patientId,
            @Parameter(description = "返回条数，默认50", example = "50") @RequestParam(required = false) Integer limit) {
        Result<?> g = ApiScopeHelper.requirePatientCaller(request);
        if (g != null) {
            return Result.propagate(g);
        }
        if (!ApiScopeHelper.assertPatientMatches(request, patientId)) {
            return Result.forbidden("无权访问");
        }
        return Result.success(instanceService.findRecentInstancesForPatient(patientId, limit));
    }

    /** 提交服药反馈结果。 */
    @Operation(summary = "提交服药结果", description = "患者对某个提醒实例返回服药结果；若已服药则结束整个提醒周期")
    @PostMapping("/instances/{instanceId}/submit")
    public Result<String> submit(
            HttpServletRequest request,
            @Parameter(description = "提醒实例ID", required = true, example = "1") @PathVariable Long instanceId,
            @RequestBody MedicationReminderSubmitDTO dto) {
        Result<?> g = ApiScopeHelper.requirePatientCaller(request);
        if (g != null) {
            return Result.propagate(g);
        }
        MedicationReminderInstance inst = medicationReminderInstanceMapper.findById(instanceId).orElse(null);
        if (inst == null || !ApiScopeHelper.assertPatientMatches(request, inst.getPatientId())) {
            return Result.forbidden("无权提交该提醒的回传");
        }
        instanceService.submit(instanceId, dto);
        return Result.success("提交成功");
    }
}

