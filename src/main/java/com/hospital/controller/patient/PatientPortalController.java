package com.hospital.controller.patient;

import com.hospital.common.response.Result;
import com.hospital.common.security.ApiScopeHelper;
import com.hospital.domain.dto.PatientDTO;
import com.hospital.domain.entity.FollowUpRecord;
import com.hospital.domain.entity.HealthIndicator;
import com.hospital.domain.entity.MedicationRecord;
import com.hospital.domain.entity.PatientRecord;
import com.hospital.service.FollowUpRecordService;
import com.hospital.service.HealthIndicatorService;
import com.hospital.service.MedicationRecordService;
import com.hospital.service.PatientRecordService;
import com.hospital.service.PatientService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/**
 * 患者门户：仅限患者令牌；路径中的患者 ID、档案 ID、随访 ID 均需校验归属。
 */

@RestController
@RequestMapping("/patient")
@Tag(name = "患者门户", description = "患者端门户相关接口")
@SecurityRequirement(name = "JWT令牌")
public class PatientPortalController {

    private final PatientService patientService;
    private final PatientRecordService patientRecordService;
    private final FollowUpRecordService followUpRecordService;
    private final HealthIndicatorService healthIndicatorService;
    private final MedicationRecordService medicationRecordService;

    public PatientPortalController(PatientService patientService,
                                   PatientRecordService patientRecordService,
                                   FollowUpRecordService followUpRecordService,
                                   HealthIndicatorService healthIndicatorService,
                                   MedicationRecordService medicationRecordService) {
        this.patientService = patientService;
        this.patientRecordService = patientRecordService;
        this.followUpRecordService = followUpRecordService;
        this.healthIndicatorService = healthIndicatorService;
        this.medicationRecordService = medicationRecordService;
    }

    @GetMapping("/info/{patientId}")
    public Result<PatientDTO> getPatientInfo(HttpServletRequest request, @PathVariable Long patientId) {
        Result<?> g = ApiScopeHelper.requirePatientCaller(request);
        if (g != null) {
            return gateway(g);
        }
        if (!ApiScopeHelper.assertPatientMatches(request, patientId)) {
            return gateway(ApiScopeHelper.forbidden("无权访问"));
        }
        return Result.success(patientService.findById(patientId));
    }

    @PutMapping("/info/{patientId}")
    public Result<PatientDTO> updatePatientInfo(HttpServletRequest request,
                                                  @PathVariable Long patientId,
                                                  @RequestBody PatientDTO patientDTO) {
        Result<?> g = ApiScopeHelper.requirePatientCaller(request);
        if (g != null) {
            return gateway(g);
        }
        if (!ApiScopeHelper.assertPatientMatches(request, patientId)) {
            return gateway(ApiScopeHelper.forbidden("无权访问"));
        }
        patientDTO.setId(patientId);
        return Result.success(patientService.update(patientDTO));
    }

    @GetMapping("/{patientId}/records")
    public Result<List<PatientRecord>> getPatientRecords(HttpServletRequest request, @PathVariable Long patientId) {
        Result<?> g = ApiScopeHelper.requirePatientCaller(request);
        if (g != null) {
            return gateway(g);
        }
        if (!ApiScopeHelper.assertPatientMatches(request, patientId)) {
            return gateway(ApiScopeHelper.forbidden("无权访问"));
        }
        return Result.success(patientRecordService.findByPatientId(patientId));
    }

    @GetMapping("/record/{recordId}")
    public Result<PatientRecord> getRecordDetail(HttpServletRequest request, @PathVariable Long recordId) {
        Result<?> g = ApiScopeHelper.requirePatientCaller(request);
        if (g != null) {
            return gateway(g);
        }
        PatientRecord rec = safePatientRecord(recordId);
        Result<?> own = ApiScopeHelper.requirePatientOwnsRecord(request, ApiScopeHelper.scopedPatientPk(request), rec);
        if (own != null) {
            return gateway(own);
        }
        return Result.success(rec);
    }

    @GetMapping("/record/{recordId}/follow-ups")
    public Result<List<FollowUpRecord>> getFollowUpRecords(HttpServletRequest request, @PathVariable Long recordId) {
        Result<?> g = ApiScopeHelper.requirePatientCaller(request);
        if (g != null) {
            return gateway(g);
        }
        PatientRecord rec = safePatientRecord(recordId);
        Result<?> own = ApiScopeHelper.requirePatientOwnsRecord(request, ApiScopeHelper.scopedPatientPk(request), rec);
        if (own != null) {
            return gateway(own);
        }
        return Result.success(followUpRecordService.findByPatientRecordId(recordId));
    }

    @GetMapping("/follow-up/{followUpId}")
    public Result<FollowUpRecord> getFollowUpDetail(HttpServletRequest request, @PathVariable Long followUpId) {
        Result<?> g = ApiScopeHelper.requirePatientCaller(request);
        if (g != null) {
            return gateway(g);
        }
        FollowUpRecord fu = safeFollowUp(followUpId);
        if (fu == null) {
            return gateway(ApiScopeHelper.forbidden("资源不存在或无权访问"));
        }
        PatientRecord rec = safePatientRecord(fu.getPatientRecordId());
        Result<?> own = ApiScopeHelper.requirePatientOwnsRecord(request, ApiScopeHelper.scopedPatientPk(request), rec);
        if (own != null) {
            return gateway(own);
        }
        return Result.success(fu);
    }

    @GetMapping("/follow-up/{followUpId}/indicators")
    public Result<List<HealthIndicator>> getHealthIndicators(HttpServletRequest request,
                                                             @PathVariable Long followUpId) {
        Result<?> gate = gateFollowUp(request, followUpId);
        if (gate != null) {
            return gateway(gate);
        }
        return Result.success(healthIndicatorService.findByFollowUpRecordId(followUpId));
    }

    @GetMapping("/follow-up/{followUpId}/medications")
    public Result<List<MedicationRecord>> getMedications(HttpServletRequest request, @PathVariable Long followUpId) {
        Result<?> gate = gateFollowUp(request, followUpId);
        if (gate != null) {
            return gateway(gate);
        }
        return Result.success(medicationRecordService.findByFollowUpRecordId(followUpId));
    }

    private Result<?> gateFollowUp(HttpServletRequest request, Long followUpId) {
        Result<?> g = ApiScopeHelper.requirePatientCaller(request);
        if (g != null) {
            return g;
        }
        FollowUpRecord fu = safeFollowUp(followUpId);
        if (fu == null) {
            return ApiScopeHelper.forbidden("资源不存在或无权访问");
        }
        PatientRecord rec = safePatientRecord(fu.getPatientRecordId());
        return ApiScopeHelper.requirePatientOwnsRecord(request, ApiScopeHelper.scopedPatientPk(request), rec);
    }

    /**
     * 网关拒绝（泛型占位）。
     */
    private static <T> Result<T> gateway(Result<?> g) {
        return Result.propagate(g);
    }

    private PatientRecord safePatientRecord(Long recordId) {
        if (recordId == null) {
            return null;
        }
        try {
            return patientRecordService.findById(recordId);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private FollowUpRecord safeFollowUp(Long followUpId) {
        if (followUpId == null) {
            return null;
        }
        try {
            return followUpRecordService.findById(followUpId);
        } catch (RuntimeException ignored) {
            return null;
        }
    }
}
