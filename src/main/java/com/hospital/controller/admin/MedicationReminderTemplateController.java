package com.hospital.controller.admin;

import com.hospital.common.response.Result;
import com.hospital.domain.entity.MedicationReminderTemplate;
import com.hospital.service.MedicationReminderTemplateService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理端或患者端 REST 接口：MedicationReminderTemplateController。详情见 Swagger 与路径注解。
 */

@RestController
@RequestMapping("/admin/medication-reminder-template")
@Tag(name = "用药提醒模板管理", description = "管理端用药提醒模板接口")
@SecurityRequirement(name = "JWT令牌")
public class MedicationReminderTemplateController {

    private final MedicationReminderTemplateService templateService;

    public MedicationReminderTemplateController(MedicationReminderTemplateService templateService) {
        this.templateService = templateService;
    }

    /** 新增提醒模板。 */
    @PostMapping
    public Result<MedicationReminderTemplate> create(@RequestBody MedicationReminderTemplate template) {
        return Result.success(templateService.create(template));
    }

    /** 更新提醒模板。 */
    @PutMapping
    public Result<MedicationReminderTemplate> update(@RequestBody MedicationReminderTemplate template) {
        return Result.success(templateService.update(template));
    }

    /** 查询全部提醒模板。 */
    @GetMapping("/list")
    public Result<List<MedicationReminderTemplate>> list() {
        return Result.success(templateService.findAll());
    }

    /** 查询启用中的提醒模板。 */
    @GetMapping("/active")
    public Result<List<MedicationReminderTemplate>> active() {
        return Result.success(templateService.findActive());
    }

    /** 删除提醒模板。 */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        templateService.delete(id);
        return Result.success("删除成功");
    }
}
