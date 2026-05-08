package com.hospital.controller.patient;

import com.hospital.common.response.Result;
import com.hospital.common.security.ApiScopeHelper;
import com.hospital.domain.entity.HealthData;
import com.hospital.domain.entity.HealthRiskAssessment;
import com.hospital.domain.entity.PatientRecord;
import com.hospital.service.HealthDataService;
import com.hospital.service.HealthRiskAssessmentService;
import com.hospital.service.PatientRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 患者端健康监测：仅限患者令牌，仅能查询本人 patientId。
 */
@Slf4j
@RestController
@RequestMapping("/patient/health-monitor")
@Tag(name = "患者健康监测", description = "患者端健康监测相关接口")
@SecurityRequirement(name = "JWT令牌")
public class PatientHealthMonitorController {

    @Autowired
    private HealthDataService healthDataService;

    @Autowired
    private HealthRiskAssessmentService assessmentService;

    @Autowired
    private PatientRecordService patientRecordService;

    private Result<?> gate(HttpServletRequest request, Long patientId) {
        Result<?> x = ApiScopeHelper.requirePatientCaller(request);
        if (x != null) {
            return x;
        }
        if (patientId == null) {
            return Result.error("患者ID不能为空");
        }
        if (!ApiScopeHelper.assertPatientMatches(request, patientId)) {
            return Result.forbidden("无权访问");
        }
        return null;
    }

    @Operation(summary = "健康监测概览")
    @GetMapping("/overview")
    public Result<Object> getHealthOverview(HttpServletRequest request,
                                            @Parameter(description = "患者ID", required = true) @RequestParam Long patientId) {
        Result<?> e = gate(request, patientId);
        if (e != null) {
            return Result.propagate(e);
        }
        return Result.success(buildOverviewPayload(patientId));
    }

    @Operation(summary = "获取健康指标趋势")
    @GetMapping("/trends")
    public Result<Object> getHealthTrends(HttpServletRequest request,
                                        @Parameter(description = "患者ID", required = true) @RequestParam Long patientId,
                                        @Parameter(description = "分析天数", example = "30") @RequestParam(required = false, defaultValue = "30") int days) {
        Result<?> e = gate(request, patientId);
        if (e != null) {
            return Result.propagate(e);
        }
        return Result.success(buildTrendsPayload(patientId, days));
    }

    @Operation(summary = "获取健康预警信息")
    @GetMapping("/alerts")
    public Result<Object> getHealthAlerts(HttpServletRequest request,
                                         @Parameter(description = "患者ID", required = true) @RequestParam Long patientId) {
        Result<?> e = gate(request, patientId);
        if (e != null) {
            return Result.propagate(e);
        }
        return Result.success(buildAlertsPayload(patientId));
    }

    @Operation(summary = "获取最新风险评估")
    @GetMapping("/risk-assessment")
    public Result<HealthRiskAssessment> getLatestRiskAssessment(HttpServletRequest request,
                                                               @Parameter(description = "患者ID", required = true) @RequestParam Long patientId) {
        Result<?> e = gate(request, patientId);
        if (e != null) {
            return Result.propagate(e);
        }
        HealthRiskAssessment assessment = assessmentService.findLatestByPatientId(patientId);
        if (assessment == null) {
            return Result.error("暂无风险评估记录");
        }
        return Result.success(assessment);
    }

    @Operation(summary = "触发自动风险评估")
    @PostMapping("/risk-assessment/auto")
    public Result<HealthRiskAssessment> triggerAutoAssessment(HttpServletRequest request,
                                                             @Parameter(description = "患者ID", required = true) @RequestParam Long patientId,
                                                             @Parameter(description = "患者档案ID", required = true) @RequestParam Long patientRecordId) {
        Result<?> e = gate(request, patientId);
        if (e != null) {
            return Result.propagate(e);
        }
        if (patientRecordId == null) {
            return Result.error("患者档案ID不能为空");
        }
        PatientRecord rec = safePatientRecord(patientRecordId);
        Result<?> own = ApiScopeHelper.requirePatientOwnsRecord(request, ApiScopeHelper.scopedPatientPk(request), rec);
        if (own != null) {
            return Result.propagate(own);
        }
        return Result.success(assessmentService.autoAssess(patientId, patientRecordId));
    }

    @Operation(summary = "多指标趋势对比")
    @GetMapping("/trends/compare")
    public Result<Object> compareTrends(HttpServletRequest request,
                                       @Parameter(description = "患者ID", required = true) @RequestParam Long patientId,
                                       @Parameter(description = "分析天数", example = "30") @RequestParam(required = false, defaultValue = "30") int days) {
        Result<?> err = gate(request, patientId);
        if (err != null) {
            return Result.propagate(err);
        }
        Map<String, Object> trends = new HashMap<>();
        trends.put("bloodPressureSystolic",
                healthDataService.getTrendAnalysis(patientId, 1, days));
        trends.put("bloodPressureDiastolic",
                healthDataService.getTrendAnalysis(patientId, 2, days));
        trends.put("bloodSugarFasting",
                healthDataService.getTrendAnalysis(patientId, 3, days));
        trends.put("bloodSugarPostprandial",
                healthDataService.getTrendAnalysis(patientId, 4, days));

        List<HealthData> recentData = healthDataService.findRecentData(patientId, null, days);
        long normalCount = recentData.stream()
                .filter(d -> d.getIsNormal() != null && d.getIsNormal() == 1)
                .count();
        double healthScore = recentData.isEmpty() ? 0 :
                (double) normalCount / recentData.size() * 100;
        trends.put("healthScore", healthScore);
        trends.put("normalRate", recentData.isEmpty() ? 0 :
                (double) normalCount / recentData.size() * 100);
        return Result.success(trends);
    }

    @Operation(summary = "健康趋势预测")
    @GetMapping("/trends/predict")
    public Result<Object> predictTrends(HttpServletRequest request,
                                       @Parameter(description = "患者ID", required = true) @RequestParam Long patientId,
                                       @Parameter(description = "数据类型", required = true) @RequestParam Integer dataType,
                                       @Parameter(description = "预测天数", example = "7") @RequestParam(required = false, defaultValue = "7") int predictDays) {
        Result<?> e = gate(request, patientId);
        if (e != null) {
            return Result.propagate(e);
        }
        if (dataType == null) {
            return Result.error("数据类型不能为空");
        }
        List<HealthData> recentData = healthDataService.findRecentData(patientId, dataType, 30);
        if (recentData.size() < 3) {
            return Result.error("数据不足，无法进行趋势预测（至少需要3条）");
        }
        double avg = recentData.stream()
                .mapToDouble(d -> d.getDataValue().doubleValue())
                .average().orElse(0.0);

        int size = recentData.size();
        double recentAvg = recentData.subList(0, Math.min(3, size)).stream()
                .mapToDouble(d -> d.getDataValue().doubleValue())
                .average().orElse(0.0);
        double earlierAvg = size > 3 ?
                recentData.subList(Math.max(0, size - 6), Math.max(0, size - 3)).stream()
                        .mapToDouble(d -> d.getDataValue().doubleValue())
                        .average().orElse(0.0) : avg;

        double trend = (recentAvg - earlierAvg) / Math.max(1, size - 3);

        List<Map<String, Object>> predictions = new ArrayList<>();
        for (int i = 1; i <= predictDays; i++) {
            Map<String, Object> prediction = new HashMap<>();
            prediction.put("day", i);
            prediction.put("predictedValue", avg + trend * i);
            prediction.put("date", java.time.LocalDate.now().plusDays(i).toString());
            predictions.add(prediction);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("currentAvg", avg);
        result.put("trend", trend > 0 ? "上升" : trend < 0 ? "下降" : "平稳");
        result.put("trendValue", trend);
        result.put("predictions", predictions);
        result.put("predictDays", predictDays);
        return Result.success(result);
    }

    @Operation(summary = "获取健康报告")
    @GetMapping("/report")
    public Result<Object> getHealthReport(HttpServletRequest request,
                                         @Parameter(description = "患者ID", required = true) @RequestParam Long patientId,
                                         @Parameter(description = "报告周期天数", example = "30") @RequestParam(required = false, defaultValue = "30") int days) {
        Result<?> e = gate(request, patientId);
        if (e != null) {
            return Result.propagate(e);
        }
        Map<String, Object> report = new HashMap<>();
        report.put("overview", buildOverviewPayload(patientId));
        report.put("trends", buildTrendsPayload(patientId, days));
        report.put("alerts", buildAlertsPayload(patientId));
        report.put("statistics", healthDataService.getStatistics(patientId, null, null, null));
        report.put("riskAssessment", assessmentService.findLatestByPatientId(patientId));
        report.put("reportDate", java.time.LocalDateTime.now().toString());
        report.put("period", days + "天");
        return Result.success(report);
    }

    private Map<String, Object> buildOverviewPayload(Long patientId) {
        List<HealthData> recentData = healthDataService.findRecentData(patientId, null, 7);
        List<HealthData> abnormalData = healthDataService.findAbnormalData(patientId);
        List<HealthData> alerts = healthDataService.getAlerts(patientId, 2);
        HealthRiskAssessment latestAssessment = assessmentService.findLatestByPatientId(patientId);
        Object statistics = healthDataService.getStatistics(patientId, null, null, null);

        Map<String, Object> overview = new HashMap<>();
        overview.put("recentDataCount", recentData.size());
        overview.put("abnormalCount", abnormalData.size());
        overview.put("alertCount", alerts.size());
        overview.put("statistics", statistics);
        overview.put("latestData", recentData.isEmpty() ? null : recentData.get(0));
        overview.put("hasAbnormal", !abnormalData.isEmpty());
        overview.put("hasAlerts", !alerts.isEmpty());
        overview.put("latestAssessment", latestAssessment);
        overview.put("riskLevel", latestAssessment != null ? latestAssessment.getOverallRiskLevel() : null);
        overview.put("riskScore", latestAssessment != null ? latestAssessment.getRiskScore() : null);
        return overview;
    }

    private Map<String, Object> buildTrendsPayload(Long patientId, int days) {
        Map<String, Object> trends = new HashMap<>();
        trends.put("bloodPressureSystolic",
                healthDataService.getTrendAnalysis(patientId, 1, days));
        trends.put("bloodPressureDiastolic",
                healthDataService.getTrendAnalysis(patientId, 2, days));
        trends.put("bloodSugarFasting",
                healthDataService.getTrendAnalysis(patientId, 3, days));
        trends.put("bloodSugarPostprandial",
                healthDataService.getTrendAnalysis(patientId, 4, days));
        return trends;
    }

    private Map<String, Object> buildAlertsPayload(Long patientId) {
        List<HealthData> allAlerts = healthDataService.getAlerts(patientId, null);
        List<HealthData> highRisk = allAlerts.stream()
                .filter(d -> d.getRiskLevel() != null && d.getRiskLevel() >= 3)
                .toList();
        List<HealthData> mediumRisk = allAlerts.stream()
                .filter(d -> d.getRiskLevel() != null && d.getRiskLevel() == 2)
                .toList();
        Map<String, Object> alerts = new HashMap<>();
        alerts.put("total", allAlerts.size());
        alerts.put("highRisk", highRisk);
        alerts.put("mediumRisk", mediumRisk);
        alerts.put("highRiskCount", highRisk.size());
        alerts.put("mediumRiskCount", mediumRisk.size());
        alerts.put("hasAlerts", !allAlerts.isEmpty());
        return alerts;
    }

    private PatientRecord safePatientRecord(Long recordId) {
        if (recordId == null) {
            return null;
        }
        try {
            return patientRecordService.findById(recordId);
        } catch (RuntimeException ignored) {
            return null;
        }
    }
}
