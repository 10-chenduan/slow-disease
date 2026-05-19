package com.hospital.controller.admin;

import com.hospital.common.response.Result;
import com.hospital.common.security.ApiScopeHelper;
import com.hospital.domain.query.DoctorParam;
import com.hospital.domain.vo.DoctorVO;
import com.hospital.service.DoctorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 医生管理控制器（管理端）
 *
 * <p>读接口 {@code /list} 供医护端下拉选择主治医生等场景；增删改与全量列表仅科室主任（userType=1）可用。</p>
 */
@Slf4j
@RestController
@RequestMapping("/admin/doctor")
@Tag(name = "医生管理", description = "医生信息管理（科室主任：全量管理与维护；普通医生：只读列表用于业务下拉）")
@SecurityRequirement(name = "JWT令牌")
public class DoctorController {

    @Autowired
    private DoctorService doctorService;

    @Operation(summary = "新增医生", description = "仅科室主任账号")
    @PostMapping
    public Result<DoctorVO> save(HttpServletRequest request, @Parameter(description = "医生信息", required = true) @RequestBody DoctorParam doctor) {
        Result<?> denied = ApiScopeHelper.requireAdminCaller(request);
        if (denied != null) {
            return Result.propagate(denied);
        }
        return Result.success(doctorService.save(doctor));
    }

    @Operation(summary = "更新医生信息", description = "仅科室主任账号")
    @PutMapping
    public Result<DoctorVO> update(HttpServletRequest request,
            @Parameter(description = "医生信息（必须包含id）", required = true) @RequestBody DoctorParam doctor) {
        Result<?> denied = ApiScopeHelper.requireAdminCaller(request);
        if (denied != null) {
            return Result.propagate(denied);
        }
        return Result.success(doctorService.update(doctor));
    }

    @Operation(summary = "根据ID查询医生")
    @GetMapping("/{id}")
    public Result<DoctorVO> findById(
            @Parameter(description = "医生ID", required = true, example = "1") @PathVariable Long id) {
        return Result.success(doctorService.findById(id));
    }

    @Operation(summary = "查询启用中的医生", description = "供档案、分组等业务下拉使用，医护均可调用")
    @GetMapping("/list")
    public Result<List<DoctorVO>> findAll() {
        return Result.success(doctorService.findAllActive());
    }

    @Operation(summary = "医生管理全量列表", description = "含停用医生，仅科室主任账号")
    @GetMapping("/manage-list")
    public Result<List<DoctorVO>> manageList(HttpServletRequest request) {
        Result<?> denied = ApiScopeHelper.requireAdminCaller(request);
        if (denied != null) {
            return Result.propagate(denied);
        }
        return Result.success(doctorService.findAllForManagement());
    }

    @Operation(summary = "根据科室查询医生")
    @GetMapping("/department/{department}")
    public Result<List<DoctorVO>> findByDepartment(
            @Parameter(description = "科室名称", required = true, example = "心内科") @PathVariable String department) {
        return Result.success(doctorService.findByDepartment(department));
    }

    @Operation(summary = "删除医生（软删除）", description = "仅科室主任账号")
    @DeleteMapping("/{id}")
    public Result<String> delete(HttpServletRequest request,
            @Parameter(description = "医生ID", required = true, example = "1") @PathVariable Long id) {
        Result<?> denied = ApiScopeHelper.requireAdminCaller(request);
        if (denied != null) {
            return Result.propagate(denied);
        }
        doctorService.deleteSoft(id);
        return Result.success("删除成功");
    }

    @Operation(summary = "更新医生状态", description = "仅科室主任账号")
    @PutMapping("/{id}/status")
    public Result<DoctorVO> updateStatus(HttpServletRequest request,
            @Parameter(description = "医生ID", required = true, example = "1") @PathVariable Long id,
            @Parameter(description = "状态（1-正常，0-停用）", required = true, example = "1") @RequestParam Integer status) {
        Result<?> denied = ApiScopeHelper.requireAdminCaller(request);
        if (denied != null) {
            return Result.propagate(denied);
        }
        return Result.success(doctorService.updateStatus(id, status));
    }
}
