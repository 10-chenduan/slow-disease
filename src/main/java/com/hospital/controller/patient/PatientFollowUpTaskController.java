package com.hospital.controller.patient;

import com.hospital.common.response.Result;
import com.hospital.common.security.ApiScopeHelper;
import com.hospital.domain.entity.FollowUpTask;
import com.hospital.domain.entity.PatientRecord;
import com.hospital.service.FollowUpTaskService;
import com.hospital.service.PatientRecordService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

@RestController
@RequestMapping("/patient/follow-up-task")
@Tag(name = "患者随访任务", description = "患者端随访任务接口")
@SecurityRequirement(name = "JWT令牌")
public class PatientFollowUpTaskController {

    private final FollowUpTaskService taskService;
    private final PatientRecordService patientRecordService;

    public PatientFollowUpTaskController(FollowUpTaskService taskService,
                                         PatientRecordService patientRecordService) {
        this.taskService = taskService;
        this.patientRecordService = patientRecordService;
    }

    @GetMapping("/pending-confirm/{patientId}")
    public Result<List<FollowUpTask>> getPendingConfirmTasks(HttpServletRequest request,
                                                             @PathVariable Long patientId) {
        Result<?> g = ApiScopeHelper.requirePatientCaller(request);
        if (g != null) {
            return gateway(g);
        }
        if (!ApiScopeHelper.assertPatientMatches(request, patientId)) {
            return gateway(ApiScopeHelper.forbidden("无权访问"));
        }
        return Result.success(taskService.findPendingConfirmByPatientId(patientId));
    }

    @PostMapping("/{taskId}/confirm")
    public Result<FollowUpTask> confirmTask(HttpServletRequest request,
                                            @PathVariable Long taskId,
                                            @RequestParam boolean confirmed,
                                            @RequestParam(required = false) String reason) {
        Result<?> g = ApiScopeHelper.requirePatientCaller(request);
        if (g != null) {
            return gateway(g);
        }
        Result<?> own = assertTaskOwnedByPatient(request, taskId);
        if (own != null) {
            return gateway(own);
        }
        return Result.success(taskService.patientConfirm(taskId, confirmed, reason));
    }

    @PostMapping("/{taskId}/evaluate")
    public Result<FollowUpTask> evaluateTask(HttpServletRequest request,
                                             @PathVariable Long taskId,
                                             @RequestParam Integer score,
                                             @RequestParam(required = false) String evaluation) {
        Result<?> g = ApiScopeHelper.requirePatientCaller(request);
        if (g != null) {
            return gateway(g);
        }
        Result<?> own = assertTaskOwnedByPatient(request, taskId);
        if (own != null) {
            return gateway(own);
        }
        return Result.success(taskService.patientEvaluate(taskId, score, evaluation));
    }

    @GetMapping("/patient-record/{patientRecordId}")
    public Result<List<FollowUpTask>> getTasksByPatientRecordId(HttpServletRequest request,
                                                                  @PathVariable Long patientRecordId) {
        Result<?> g = ApiScopeHelper.requirePatientCaller(request);
        if (g != null) {
            return gateway(g);
        }
        PatientRecord rec = safeRecord(patientRecordId);
        Result<?> own = ApiScopeHelper.requirePatientOwnsRecord(request, ApiScopeHelper.scopedPatientPk(request), rec);
        if (own != null) {
            return gateway(own);
        }
        return Result.success(taskService.findByPatientRecordId(patientRecordId));
    }

    private Result<?> assertTaskOwnedByPatient(HttpServletRequest request, Long taskId) {
        FollowUpTask t = safeTask(taskId);
        if (t == null) {
            return Result.forbidden("任务不存在或无权访问");
        }
        PatientRecord rec = safeRecord(t.getPatientRecordId());
        return ApiScopeHelper.requirePatientOwnsRecord(request, ApiScopeHelper.scopedPatientPk(request), rec);
    }

    private PatientRecord safeRecord(Long recordId) {
        if (recordId == null) {
            return null;
        }
        try {
            return patientRecordService.findById(recordId);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private FollowUpTask safeTask(Long taskId) {
        if (taskId == null) {
            return null;
        }
        try {
            return taskService.findById(taskId);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static <T> Result<T> gateway(Result<?> g) {
        return Result.propagate(g);
    }
}
