package com.hospital.controller.admin;

import com.hospital.common.response.Result;
import com.hospital.domain.query.DoctorParam;
import com.hospital.domain.vo.DoctorVO;
import com.hospital.service.DoctorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 医生管理控制器（管理端）
 */
@Slf4j
@RestController
@RequestMapping("/admin/doctor")
@Tag(name = "医生管理", description = "医生信息管理相关接口（管理端）")
@SecurityRequirement(name = "JWT令牌")
public class DoctorController {

    @Autowired
    private DoctorService doctorService;
    
    /**
     * 新增医生
     */
    @Operation(summary = "新增医生", description = "创建新的医生信息")
    @PostMapping
    public Result<DoctorVO> save(
            @Parameter(description = "医生信息", required = true) @RequestBody DoctorParam doctor) {
        return Result.success(doctorService.save(doctor));
    }
    
    /**
     * 更新医生信息
     */
    @Operation(summary = "更新医生信息", description = "更新现有医生的信息")
    @PutMapping
    public Result<DoctorVO> update(
            @Parameter(description = "医生信息（必须包含id）", required = true) @RequestBody DoctorParam doctor) {
        return Result.success(doctorService.update(doctor));
    }
    
    /**
     * 根据ID查询医生
     */
    @Operation(summary = "根据ID查询医生", description = "根据医生ID获取医生详细信息")
    @GetMapping("/{id}")
    public Result<DoctorVO> findById(
            @Parameter(description = "医生ID", required = true, example = "1") @PathVariable Long id) {
        return Result.success(doctorService.findById(id));
    }
    
    /**
     * 查询所有正常状态的医生
     */
    @Operation(summary = "查询所有正常状态的医生", description = "查询所有状态为正常（status=1）的医生列表")
    @GetMapping("/list")
    public Result<List<DoctorVO>> findAll() {
        return Result.success(doctorService.findAllActive());
    }
    
    /**
     * 根据科室查询医生
     */
    @Operation(summary = "根据科室查询医生", description = "根据科室名称查询该科室的所有医生")
    @GetMapping("/department/{department}")
    public Result<List<DoctorVO>> findByDepartment(
            @Parameter(description = "科室名称", required = true, example = "心内科") @PathVariable String department) {
        return Result.success(doctorService.findByDepartment(department));
    }
    
    /**
     * 删除医生（软删除）
     */
    @Operation(summary = "删除医生", description = "根据医生ID删除医生（软删除，将状态设为0）")
    @DeleteMapping("/{id}")
    public Result<String> delete(
            @Parameter(description = "医生ID", required = true, example = "1") @PathVariable Long id) {
        doctorService.deleteSoft(id);
        return Result.success("删除成功");
    }
    
    /**
     * 更新医生状态
     */
    @Operation(summary = "更新医生状态", description = "更新医生的启用/停用状态")
    @PutMapping("/{id}/status")
    public Result<DoctorVO> updateStatus(
            @Parameter(description = "医生ID", required = true, example = "1") @PathVariable Long id,
            @Parameter(description = "状态（1-正常，0-停用）", required = true, example = "1") @RequestParam Integer status) {
        return Result.success(doctorService.updateStatus(id, status));
    }
}

