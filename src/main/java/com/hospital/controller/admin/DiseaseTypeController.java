package com.hospital.controller.admin;

import com.hospital.common.response.Result;
import com.hospital.domain.query.DiseaseTypeParam;
import com.hospital.domain.vo.DiseaseTypeVO;
import com.hospital.service.DiseaseTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 疾病类型管理控制器（管理端）
 */
@Slf4j
@RestController
@RequestMapping("/admin/disease-type")
@Tag(name = "疾病类型管理", description = "疾病类型管理相关接口（管理端）")
@SecurityRequirement(name = "JWT令牌")
public class DiseaseTypeController {

    @Autowired
    private DiseaseTypeService diseaseTypeService;
    
    /**
     * 新增疾病类型
     */
    @Operation(summary = "新增疾病类型", description = "创建新的疾病类型")
    @PostMapping
    public Result<DiseaseTypeVO> save(
            @Parameter(description = "疾病类型信息", required = true) @RequestBody DiseaseTypeParam diseaseType) {
        return Result.success(diseaseTypeService.save(diseaseType));
    }
    
    /**
     * 更新疾病类型
     */
    @Operation(summary = "更新疾病类型", description = "更新现有疾病类型的信息")
    @PutMapping
    public Result<DiseaseTypeVO> update(
            @Parameter(description = "疾病类型信息（必须包含id）", required = true) @RequestBody DiseaseTypeParam diseaseType) {
        return Result.success(diseaseTypeService.update(diseaseType));
    }
    
    /**
     * 根据ID查询疾病类型
     */
    @Operation(summary = "根据ID查询疾病类型", description = "根据疾病类型ID获取详细信息")
    @GetMapping("/{id}")
    public Result<DiseaseTypeVO> findById(
            @Parameter(description = "疾病类型ID", required = true, example = "1") @PathVariable Long id) {
        return Result.success(diseaseTypeService.findById(id));
    }
    
    /**
     * 查询所有正常状态的疾病类型
     */
    @Operation(summary = "查询所有正常状态的疾病类型", description = "查询所有状态为正常（status=1）的疾病类型列表")
    @GetMapping("/list")
    public Result<List<DiseaseTypeVO>> findAll() {
        return Result.success(diseaseTypeService.findAllActive());
    }
    
    /**
     * 根据分类查询疾病类型
     */
    @Operation(summary = "根据分类查询疾病类型", description = "根据疾病分类名称查询该分类下的所有疾病类型")
    @GetMapping("/category/{category}")
    public Result<List<DiseaseTypeVO>> findByCategory(
            @Parameter(description = "疾病分类名称", required = true, example = "心血管类") @PathVariable String category) {
        return Result.success(diseaseTypeService.findByCategory(category));
    }
    
    /**
     * 删除疾病类型
     */
    @Operation(summary = "删除疾病类型", description = "根据疾病类型ID删除疾病类型（注意：如果有关联的患者档案，可能不允许删除）")
    @DeleteMapping("/{id}")
    public Result<String> delete(
            @Parameter(description = "疾病类型ID", required = true, example = "1") @PathVariable Long id) {
        diseaseTypeService.deleteById(id);
        return Result.success("删除成功");
    }
    
    /**
     * 更新疾病类型状态
     */
    @Operation(summary = "更新疾病类型状态", description = "更新疾病类型的启用/停用状态")
    @PutMapping("/{id}/status")
    public Result<DiseaseTypeVO> updateStatus(
            @Parameter(description = "疾病类型ID", required = true, example = "1") @PathVariable Long id,
            @Parameter(description = "状态（1-正常，0-停用）", required = true, example = "1") @RequestParam Integer status) {
        return Result.success(diseaseTypeService.updateStatus(id, status));
    }
}

