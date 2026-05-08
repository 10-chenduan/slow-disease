package com.hospital.controller.admin;

import com.hospital.common.response.Result;
import com.hospital.domain.dto.MedicationReminderInstanceDTO;
import com.hospital.domain.dto.MedicationReminderManualDispatchRequest;
import com.hospital.domain.entity.MedicationReminderRule;
import com.hospital.service.MedicationReminderInstanceService;
import com.hospital.service.MedicationReminderRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 医护端：用药提醒规则管理
 */
@Slf4j
@RestController
@RequestMapping("/admin/medication-reminder-rule")
@Tag(name = "用药提醒规则管理", description = "医护端用药提醒规则接口")
@SecurityRequirement(name = "JWT令牌")
public class MedicationReminderRuleController {

    @Autowired
    private MedicationReminderRuleService ruleService;
    @Autowired
    private MedicationReminderInstanceService instanceService;

    /**
     * 手动下发：写入与 Cron 调度相同结构的实例（{@code remind_status=1}），患者端立即出现在「待处理」列表。
     * <ul>
     *   <li>管理员：可选用任意启用规则；{@code items} 空则按患者首条档案病种自动选至多 5 条启用规则。</li>
     *   <li>医生：仅可选用本人创建的启用规则；自动挑选时也只从本人规则中筛选。</li>
     * </ul>
     */
    @Operation(summary = "手动为患者下发用药提醒实例")
    @PostMapping("/manual-dispatch")
    public Result<List<MedicationReminderInstanceDTO>> manualDispatch(
            HttpServletRequest request,
            @Parameter(description = "patientId/patientNo + 可选 items") @RequestBody MedicationReminderManualDispatchRequest body) {
        try {
            return Result.success(instanceService.manualDispatch(request, body));
        } catch (IllegalArgumentException e) {
            return Result.error(Result.CODE_BAD_REQUEST, e.getMessage());
        }
    }

    /** 新增用药提醒规则。 */
    @Operation(summary = "创建用药提醒规则")
    @PostMapping
    public Result<MedicationReminderRule> create(
            @Parameter(description = "规则信息", required = true) @RequestBody MedicationReminderRule rule) {
        return Result.success(ruleService.create(rule));
    }

    /** 更新用药提醒规则。 */
    @Operation(summary = "更新用药提醒规则")
    @PutMapping
    public Result<MedicationReminderRule> update(
            @Parameter(description = "规则信息", required = true) @RequestBody MedicationReminderRule rule) {
        return Result.success(ruleService.update(rule));
    }

    /** 按ID查询规则详情。 */
    @Operation(summary = "根据ID查询用药提醒规则")
    @GetMapping("/{id}")
    public Result<MedicationReminderRule> findById(
            @Parameter(description = "规则ID", required = true) @PathVariable Long id) {
        return Result.success(ruleService.findById(id));
    }

    /** 查询全部规则。 */
    @Operation(summary = "查询全部用药提醒规则")
    @GetMapping("/list")
    public Result<List<MedicationReminderRule>> list() {
        return Result.success(ruleService.findAll());
    }

    /** 删除规则。 */
    @Operation(summary = "删除用药提醒规则")
    @DeleteMapping("/{id}")
    public Result<String> delete(
            @Parameter(description = "规则ID", required = true) @PathVariable Long id) {
        ruleService.delete(id);
        return Result.success("删除成功");
    }

    /** 查询患者端提醒回传记录。 */
    @Operation(summary = "查询患者用药提醒回传记录", description = "管理端查看患者对用药提醒的回传结果（已服药/未服药/回传时间）")
    @GetMapping("/submission/list")
    public Result<List<MedicationReminderInstanceDTO>> submissionList(
            HttpServletRequest request,
            @Parameter(description = "患者ID（可选，不传则返回最近全量）", example = "1")
            @RequestParam(required = false) Long patientId,
            @Parameter(description = "返回条数，默认100，最大500", example = "100")
            @RequestParam(required = false, defaultValue = "100") Integer limit) {
        return Result.success(instanceService.findRecentInstancesForAdmin(request, patientId, limit));
    }

    /** 批量查询患者最近一次提醒状态。 */
    @Operation(summary = "批量查询患者最近一次用药提醒状态", description = "用于健康数据监控等列表，按患者ID返回最近一条已发送提醒实例；patientIds 为逗号分隔")
    @GetMapping("/submission/latest-by-patient-ids")
    public Result<Map<Long, MedicationReminderInstanceDTO>> latestByPatientIds(
            @Parameter(description = "逗号分隔的患者ID，如 1,2,3", example = "1,2,3")
            @RequestParam(required = false) String patientIds) {
        if (patientIds == null || patientIds.isBlank()) {
            return Result.success(Map.of());
        }
        List<Long> ids = Arrays.stream(patientIds.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toList());
        return Result.success(instanceService.findLatestReminderByPatientIds(ids));
    }
}

