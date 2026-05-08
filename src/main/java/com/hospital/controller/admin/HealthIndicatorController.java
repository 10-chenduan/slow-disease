package com.hospital.controller.admin;

import com.hospital.common.response.Result;
import com.hospital.domain.entity.HealthIndicator;
import com.hospital.service.HealthIndicatorService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理端或患者端 REST 接口：HealthIndicatorController。详情见 Swagger 与路径注解。
 */

@RestController
@RequestMapping("/admin/health-indicator")
@Tag(name = "健康指标管理", description = "管理端健康指标接口")
@SecurityRequirement(name = "JWT令牌")
public class HealthIndicatorController {

    private final HealthIndicatorService healthIndicatorService;

    public HealthIndicatorController(HealthIndicatorService healthIndicatorService) {
        this.healthIndicatorService = healthIndicatorService;
    }

    /** 新增健康指标。 */
    @PostMapping
    public Result<HealthIndicator> save(@RequestBody HealthIndicator healthIndicator) {
        return Result.success(healthIndicatorService.save(healthIndicator));
    }

    /** 批量新增健康指标。 */
    @PostMapping("/batch")
    public Result<List<HealthIndicator>> saveBatch(@RequestBody List<HealthIndicator> indicators) {
        return Result.success(healthIndicatorService.saveBatch(indicators));
    }

    /** 按随访记录ID查询指标列表。 */
    @GetMapping("/follow-up-record/{followUpRecordId}")
    public Result<List<HealthIndicator>> findByFollowUpRecordId(@PathVariable Long followUpRecordId) {
        return Result.success(healthIndicatorService.findByFollowUpRecordId(followUpRecordId));
    }

    /** 查询某档案某类型的最新指标。 */
    @GetMapping("/latest")
    public Result<List<HealthIndicator>> findLatest(@RequestParam Long patientRecordId,
                                                    @RequestParam Integer indicatorType) {
        return Result.success(healthIndicatorService.findLatestByPatientRecordAndType(patientRecordId, indicatorType));
    }

    /** 按ID查询指标详情。 */
    @GetMapping("/{id}")
    public Result<HealthIndicator> findById(@PathVariable Long id) {
        return Result.success(healthIndicatorService.findById(id));
    }

    /** 更新健康指标。 */
    @PutMapping
    public Result<HealthIndicator> update(@RequestBody HealthIndicator healthIndicator) {
        return Result.success(healthIndicatorService.update(healthIndicator));
    }

    /** 删除健康指标。 */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        healthIndicatorService.delete(id);
        return Result.success("删除成功");
    }
}
