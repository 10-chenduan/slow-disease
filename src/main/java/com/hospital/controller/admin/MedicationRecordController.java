package com.hospital.controller.admin;

import com.hospital.common.response.Result;
import com.hospital.domain.entity.MedicationRecord;
import com.hospital.service.MedicationRecordService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理端或患者端 REST 接口：MedicationRecordController。详情见 Swagger 与路径注解。
 */

@Slf4j
@RestController
@RequestMapping("/admin/medication-record")
@Tag(name = "用药记录管理", description = "管理端用药记录接口")
@SecurityRequirement(name = "JWT令牌")
public class MedicationRecordController {
    
    @Autowired
    private MedicationRecordService medicationRecordService;
    
    /** 新增用药记录。 */
    @PostMapping
    public Result<MedicationRecord> save(@RequestBody MedicationRecord medicationRecord) {
        return Result.success(medicationRecordService.save(medicationRecord));
    }

    /** 批量新增用药记录。 */
    @PostMapping("/batch")
    public Result<List<MedicationRecord>> saveBatch(@RequestBody List<MedicationRecord> records) {
        return Result.success(medicationRecordService.saveBatch(records));
    }

    /** 更新用药记录。 */
    @PutMapping
    public Result<MedicationRecord> update(@RequestBody MedicationRecord medicationRecord) {
        return Result.success(medicationRecordService.update(medicationRecord));
    }

    /** 按ID查询用药记录。 */
    @GetMapping("/{id}")
    public Result<MedicationRecord> findById(@PathVariable Long id) {
        return Result.success(medicationRecordService.findById(id));
    }

    /** 按随访记录ID查询用药列表。 */
    @GetMapping("/follow-up-record/{followUpRecordId}")
    public Result<List<MedicationRecord>> findByFollowUpRecordId(@PathVariable Long followUpRecordId) {
        return Result.success(medicationRecordService.findByFollowUpRecordId(followUpRecordId));
    }

    /** 删除用药记录。 */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        medicationRecordService.delete(id);
        return Result.success("删除成功", null);
    }
}

