package com.hospital.controller.admin;

import com.hospital.common.response.Result;
import com.hospital.domain.entity.HealthRiskAssessment;
import com.hospital.service.HealthRiskAssessmentService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理端或患者端 REST 接口：HealthRiskAssessmentController。详情见 Swagger 与路径注解。
 */

@RestController
@RequestMapping("/admin/health-risk-assessment")
@Tag(name = "风险评估管理", description = "管理端健康风险评估接口")
@SecurityRequirement(name = "JWT令牌")
public class HealthRiskAssessmentController {

    private final HealthRiskAssessmentService assessmentService;

    public HealthRiskAssessmentController(HealthRiskAssessmentService assessmentService) {
        this.assessmentService = assessmentService;
    }

    /** 触发单个患者自动风险评估。 */
    @PostMapping("/auto-assess")
    public Result<HealthRiskAssessment> autoAssess(@RequestParam Long patientId,
                                                   @RequestParam Long patientRecordId) {
        return Result.success(assessmentService.autoAssess(patientId, patientRecordId));
    }

    /** 按ID查询风险评估详情。 */
    @GetMapping("/{id}")
    public Result<HealthRiskAssessment> findById(@PathVariable Long id) {
        return Result.success(assessmentService.findById(id));
    }

    /** 查询患者最新一次风险评估。 */
    @GetMapping("/patient/{patientId}/latest")
    public Result<HealthRiskAssessment> findLatest(@PathVariable Long patientId) {
        return Result.success(assessmentService.findLatestByPatientId(patientId));
    }

    /** 查询近N天高风险患者评估记录。 */
    @GetMapping("/high-risk")
    public Result<List<HealthRiskAssessment>> findHighRiskPatients(@RequestParam(defaultValue = "30") int days) {
        return Result.success(assessmentService.findHighRiskPatients(days));
    }

    /** 批量执行风险评估。 */
    @PostMapping("/batch-assess")
    public Result<Object> batchAssess(@RequestBody List<Long> patientRecordIds) {
        return Result.success(assessmentService.batchAssess(patientRecordIds));
    }

    /** 标记评估报告已生成。 */
    @PostMapping("/{id}/generate-report")
    public Result<HealthRiskAssessment> generateReport(@PathVariable Long id) {
        HealthRiskAssessment assessment = assessmentService.findById(id);
        assessment.setReportGenerated(1);
        return Result.success(assessmentService.save(assessment));
    }

    /** 查询评估历史（分页）。 */
    @GetMapping("/history")
    public Result<Page<HealthRiskAssessment>> findHistory(@RequestParam(required = false) Long patientId,
                                                          @RequestParam(required = false) Long patientRecordId,
                                                          @RequestParam(required = false) Integer riskLevel,
                                                          @RequestParam(defaultValue = "1") Integer page,
                                                          @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(assessmentService.findHistory(patientId, patientRecordId, riskLevel, page, size));
    }

    /** 管理端分页查询评估列表。 */
    @GetMapping("/page")
    public Result<Page<HealthRiskAssessment>> findPage(@RequestParam(required = false) String patientName,
                                                       @RequestParam(required = false) Integer riskLevel,
                                                       @RequestParam(defaultValue = "1") Integer page,
                                                       @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(assessmentService.findPage(patientName, riskLevel, page, size));
    }

    /** 获取患者风险趋势分析。 */
    @GetMapping("/patient/{patientId}/trend-analysis")
    public Result<Object> getTrendAnalysis(@PathVariable Long patientId,
                                           @RequestParam(defaultValue = "6") int months) {
        return Result.success(assessmentService.getTrendAnalysis(patientId, months));
    }

    /** 生成评估详细报告数据。 */
    @GetMapping("/{id}/detailed-report")
    public Result<Object> generateDetailedReport(@PathVariable Long id) {
        return Result.success(assessmentService.generateDetailedReport(id));
    }

    /** 更新风险评估记录。 */
    @PutMapping
    public Result<HealthRiskAssessment> update(@RequestBody HealthRiskAssessment assessment) {
        return Result.success(assessmentService.update(assessment));
    }

    /** 删除风险评估记录。 */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        assessmentService.delete(id);
        return Result.success("删除成功");
    }
}
