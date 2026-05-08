package com.hospital.controller.admin;

import com.hospital.common.response.Result;
import com.hospital.common.security.ApiScopeHelper;
import com.hospital.domain.entity.PatientRecord;
import com.hospital.service.PatientRecordService;

import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * 管理端或患者端 REST 接口：PatientRecordController。详情见 Swagger 与路径注解。
 */

@RestController
@RequestMapping("/admin/patient-record")
@Tag(name = "患者档案管理", description = "管理端患者档案相关接口")
@SecurityRequirement(name = "JWT令牌")
public class PatientRecordController {

    private final PatientRecordService patientRecordService;

    public PatientRecordController(PatientRecordService patientRecordService) {
        this.patientRecordService = patientRecordService;
    }

    /** 新增患者档案。 */
    @PostMapping
    public Result<PatientRecord> save(HttpServletRequest request, @RequestBody PatientRecord patientRecord) {
        if (Integer.valueOf(2).equals(ApiScopeHelper.userType(request))) {
            Long self = ApiScopeHelper.scopedDoctorBizPk(request);
            if (self != null) {
                patientRecord.setDoctorId(self);
            }
        }
        return Result.success(patientRecordService.save(patientRecord));
    }

    /** 更新患者档案。 */
    @PutMapping
    public Result<PatientRecord> update(HttpServletRequest request, @RequestBody PatientRecord patientRecord) {
        if (Integer.valueOf(2).equals(ApiScopeHelper.userType(request))) {
            Long self = ApiScopeHelper.scopedDoctorBizPk(request);
            if (self != null) {
                patientRecord.setDoctorId(self);
            }
        }
        return Result.success(patientRecordService.update(patientRecord));
    }

    /** 按ID查询档案详情。 */
    @GetMapping("/{id}")
    public Result<PatientRecord> findById(@PathVariable Long id) {
        return Result.success(patientRecordService.findById(id));
    }

    /** 查询某患者全部档案。 */
    @GetMapping("/patient/{patientId}")
    public Result<List<PatientRecord>> findByPatientId(@PathVariable Long patientId) {
        return Result.success(patientRecordService.findByPatientId(patientId));
    }

    /** 条件分页查询档案。 */
    @GetMapping("/page")
    public Result<Page<PatientRecord>> findPage(HttpServletRequest request,
                                                @RequestParam(required = false) Long patientId,
                                                @RequestParam(required = false) Long doctorId,
                                                @RequestParam(required = false) Long diseaseTypeId,
                                                @RequestParam(required = false) Integer recordStatus,
                                                @RequestParam(defaultValue = "1") Integer page,
                                                @RequestParam(defaultValue = "10") Integer size) {
        Long scoped = ApiScopeHelper.resolveDoctorScopeFilter(request, doctorId);
        return Result.success(patientRecordService.findPage(patientId, scoped, diseaseTypeId, recordStatus, page, size));
    }

    /** 查询近期需要随访的档案。 */
    @GetMapping("/need-follow-up")
    public Result<List<PatientRecord>> findNeedFollowUp(HttpServletRequest request) {
        List<PatientRecord> list = patientRecordService.findNeedFollowUp();
        Long scoped = ApiScopeHelper.resolveDoctorScopeFilter(request, null);
        if (scoped != null) {
            list = list.stream().filter(r -> Objects.equals(scoped, r.getDoctorId())).toList();
        }
        return Result.success(list);
    }

    /** 更新档案的下次随访日期。 */
    @PutMapping("/{id}/next-follow-up-date")
    public Result<String> updateNextFollowUpDate(@PathVariable Long id,
                                                 @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate nextFollowUpDate) {
        patientRecordService.updateNextFollowUpDate(id, nextFollowUpDate);
        return Result.success("更新成功");
    }

    /** 删除患者档案。 */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        patientRecordService.delete(id);
        return Result.success("删除成功");
    }
}
