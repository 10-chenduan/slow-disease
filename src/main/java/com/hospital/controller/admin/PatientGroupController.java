package com.hospital.controller.admin;

import com.hospital.common.response.Result;
import com.hospital.common.security.ApiScopeHelper;
import com.hospital.domain.query.PatientGroupParam;

import jakarta.servlet.http.HttpServletRequest;
import com.hospital.domain.vo.PatientGroupMemberVO;
import com.hospital.domain.vo.PatientGroupVO;
import com.hospital.service.PatientGroupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理端或患者端 REST 接口：PatientGroupController。详情见 Swagger 与路径注解。
 */

@Slf4j
@RestController
@RequestMapping("/admin/patient-group")
@Tag(name = "患者分组管理", description = "患者分组管理接口")
@SecurityRequirement(name = "JWT令牌")
public class PatientGroupController {

    @Autowired
    private PatientGroupService groupService;

    @Operation(summary = "创建患者分组")
    @PostMapping
    public Result<PatientGroupVO> save(@RequestBody PatientGroupParam group) {
        return Result.success(groupService.save(group));
    }

    @Operation(summary = "更新患者分组")
    @PutMapping
    public Result<PatientGroupVO> update(@RequestBody PatientGroupParam group) {
        return Result.success(groupService.update(group));
    }

    @Operation(summary = "根据ID查询分组")
    @GetMapping("/{id}")
    public Result<PatientGroupVO> findById(
            @Parameter(description = "分组ID", required = true, example = "1") @PathVariable Long id) {
        return Result.success(groupService.findById(id));
    }

    @Operation(summary = "查询医生的分组")
    @GetMapping("/doctor/{doctorId}")
    public Result<List<PatientGroupVO>> findByDoctorId(
            HttpServletRequest request,
            @Parameter(description = "医生ID", required = true, example = "1") @PathVariable Long doctorId) {
        if (ApiScopeHelper.deniesDoctorPath(request, doctorId)) {
            return Result.forbidden("无权查看其他医生的患者分组");
        }
        return Result.success(groupService.findByDoctorId(doctorId));
    }

    @Operation(summary = "查询启用分组")
    @GetMapping("/list")
    public Result<List<PatientGroupVO>> findAllActive() {
        return Result.success(groupService.findAllActive());
    }

    @Operation(summary = "删除分组")
    @DeleteMapping("/{id}")
    public Result<String> delete(
            @Parameter(description = "分组ID", required = true, example = "1") @PathVariable Long id) {
        groupService.delete(id);
        return Result.success("删除成功");
    }

    @Operation(summary = "添加患者到分组")
    @PostMapping("/{groupId}/member")
    public Result<PatientGroupMemberVO> addMember(
            @PathVariable Long groupId,
            @RequestParam Long patientId,
            @RequestParam(required = false) String remark) {
        return Result.success(groupService.addMember(groupId, patientId, remark));
    }

    @Operation(summary = "从分组移除患者")
    @DeleteMapping("/{groupId}/member/{patientId}")
    public Result<String> removeMember(@PathVariable Long groupId, @PathVariable Long patientId) {
        groupService.removeMember(groupId, patientId);
        return Result.success("移除成功");
    }

    @Operation(summary = "查询分组成员")
    @GetMapping("/{groupId}/members")
    public Result<List<PatientGroupMemberVO>> findMembers(@PathVariable Long groupId) {
        return Result.success(groupService.findMembersByGroupId(groupId));
    }

    @Operation(summary = "查询患者所在分组")
    @GetMapping("/patient/{patientId}/groups")
    public Result<List<PatientGroupMemberVO>> findGroupsByPatientId(@PathVariable Long patientId) {
        return Result.success(groupService.findGroupsByPatientId(patientId));
    }

    @Operation(summary = "批量添加患者到分组")
    @PostMapping("/{groupId}/members/batch")
    public Result<String> batchAddMembers(@PathVariable Long groupId, @RequestBody List<Long> patientIds) {
        groupService.batchAddMembers(groupId, patientIds);
        return Result.success("批量添加成功");
    }
}

