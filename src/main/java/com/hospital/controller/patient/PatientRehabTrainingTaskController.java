package com.hospital.controller.patient;

import com.hospital.common.response.Result;
import com.hospital.common.security.ApiScopeHelper;
import com.hospital.domain.query.RehabTrainingPhotoUploadParam;

import jakarta.servlet.http.HttpServletRequest;
import com.hospital.domain.dto.RehabTrainingTaskDTO;
import com.hospital.domain.vo.RehabTrainingUploadVO;
import com.hospital.service.PatientRehabTrainingTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 患者端：康复训练任务（上传训练照片）
 *
 * 实现说明：
 * - 复用 follow_up_task 表：taskType=3 作为「康复训练任务」
 * - 训练照片 URL 默认存放在 FollowUpTask.patientEvaluation 内部字段 photoUrl（JSON 字符串）
 */
@RestController
@RequestMapping("/patient/rehab-training-tasks")
@Tag(name = "患者康复训练任务", description = "患者端康复训练任务：展示与训练照片上传")
@SecurityRequirement(name = "JWT令牌")
public class PatientRehabTrainingTaskController {

    private final PatientRehabTrainingTaskService rehabTrainingTaskService;

    public PatientRehabTrainingTaskController(PatientRehabTrainingTaskService rehabTrainingTaskService) {
        this.rehabTrainingTaskService = rehabTrainingTaskService;
    }

    /** 查询患者待上传照片的康复训练任务。 */
    @Operation(summary = "查询待上传的康复训练任务", description = "返回患者当前仍待上传训练照片的训练任务列表")
    @GetMapping("/open")
    public Result<List<RehabTrainingTaskDTO>> findOpenTasks(
            HttpServletRequest request,
            @Parameter(description = "患者ID", required = true, example = "1") @RequestParam Long patientId) {
        Result<?> g = ApiScopeHelper.requirePatientCaller(request);
        if (g != null) {
            return Result.propagate(g);
        }
        if (!ApiScopeHelper.assertPatientMatches(request, patientId)) {
            return Result.forbidden("无权访问");
        }
        return Result.success(rehabTrainingTaskService.findOpenTasks(patientId));
    }

    /** 查询患者近期训练任务（含历史）。 */
    @Operation(summary = "查询近期康复训练任务", description = "返回患者近期康复训练任务，包含待完成与已完成历史")
    @GetMapping("/list")
    public Result<List<RehabTrainingTaskDTO>> findRecentTasks(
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
        return Result.success(rehabTrainingTaskService.findRecentTasks(patientId, limit));
    }

    /** 上传训练照片并回写任务记录。 */
    @Operation(summary = "上传训练照片", description = "患者对某个康复训练任务上传训练照片；multipart 表单字段名为 photo")
    @PostMapping(value = "/{taskId}/upload-photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<RehabTrainingUploadVO> uploadPhoto(
            HttpServletRequest request,
            @Parameter(description = "任务ID", required = true, example = "1") @PathVariable Long taskId,
            @Parameter(description = "患者ID（用于校验归属）", required = true, example = "1") @RequestParam Long patientId,
            @Parameter(description = "训练照片文件", required = true) @RequestParam("photo") MultipartFile photo) {
        Result<?> g = ApiScopeHelper.requirePatientCaller(request);
        if (g != null) {
            return Result.propagate(g);
        }
        if (!ApiScopeHelper.assertPatientMatches(request, patientId)) {
            return Result.forbidden("无权上传");
        }
        RehabTrainingPhotoUploadParam param = new RehabTrainingPhotoUploadParam();
        param.setPatientId(patientId);
        return Result.success(rehabTrainingTaskService.uploadPhoto(taskId, param.getPatientId(), photo));
    }

    @Operation(summary = "撤销训练照片", description = "仅在任务当日 08:00–20:00 内可撤销已上传的训练照片，撤销后可重新上传")
    @PostMapping("/{taskId}/revoke-photo")
    public Result<Void> revokePhoto(
            HttpServletRequest request,
            @Parameter(description = "任务ID", required = true) @PathVariable Long taskId,
            @Parameter(description = "患者ID", required = true) @RequestParam Long patientId) {
        Result<?> g = ApiScopeHelper.requirePatientCaller(request);
        if (g != null) {
            return Result.propagate(g);
        }
        if (!ApiScopeHelper.assertPatientMatches(request, patientId)) {
            return Result.forbidden("无权操作");
        }
        rehabTrainingTaskService.revokePhoto(taskId, patientId);
        return Result.success();
    }
}

