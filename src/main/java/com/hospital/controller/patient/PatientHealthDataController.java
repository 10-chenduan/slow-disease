package com.hospital.controller.patient;

import com.hospital.common.response.Result;
import com.hospital.common.security.ApiScopeHelper;
import com.hospital.domain.entity.HealthData;
import com.hospital.domain.entity.PatientRecord;
import com.hospital.mapper.PatientRecordMapper;
import com.hospital.service.HealthDataService;
import com.hospital.service.HealthRiskAssessmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 患者端健康数据：仅限患者令牌，且仅能维护本人 patientId。
 */
@RestController
@RequestMapping("/patient/health-data")
@Tag(name = "患者健康数据", description = "患者端健康数据录入与查询")
@SecurityRequirement(name = "JWT令牌")
public class PatientHealthDataController {

    private final HealthDataService healthDataService;
    private final HealthRiskAssessmentService healthRiskAssessmentService;
    private final PatientRecordMapper patientRecordMapper;

    public PatientHealthDataController(HealthDataService healthDataService,
                                       HealthRiskAssessmentService healthRiskAssessmentService,
                                       PatientRecordMapper patientRecordMapper) {
        this.healthDataService = healthDataService;
        this.healthRiskAssessmentService = healthRiskAssessmentService;
        this.patientRecordMapper = patientRecordMapper;
    }

    @Operation(summary = "录入健康数据")
    @PostMapping("/entry")
    public Result<HealthData> save(HttpServletRequest request, @RequestBody HealthData healthData) {
        Result<?> g = ApiScopeHelper.requirePatientCaller(request);
        if (g != null) {
            return gateway(g);
        }
        if (healthData.getPatientId() == null) {
            return Result.error("患者ID不能为空");
        }
        if (!ApiScopeHelper.assertPatientMatches(request, healthData.getPatientId())) {
            return gateway(ApiScopeHelper.forbidden("仅能录入本人数据"));
        }
        if (healthData.getDataType() == null) return Result.error("数据类型不能为空");
        if (healthData.getDataValue() == null) return Result.error("数据值不能为空");
        if (healthData.getMeasureTime() == null) healthData.setMeasureTime(LocalDateTime.now());
        HealthData saved = healthDataService.save(healthData);
        triggerRealtimeAssessment(saved.getPatientId());
        return Result.success(saved);
    }

    @Operation(summary = "批量录入健康数据")
    @PostMapping("/entry/batch")
    public Result<List<HealthData>> saveBatch(HttpServletRequest request, @RequestBody List<HealthData> dataList) {
        Result<?> g = ApiScopeHelper.requirePatientCaller(request);
        if (g != null) {
            return gateway(g);
        }
        if (dataList == null || dataList.isEmpty()) return Result.error("数据列表不能为空");
        Long self = ApiScopeHelper.scopedPatientPk(request);
        for (HealthData d : dataList) {
            if (d.getPatientId() == null || !self.equals(d.getPatientId())) {
                return gateway(ApiScopeHelper.forbidden("仅能录入本人数据"));
            }
            if (d.getMeasureTime() == null) d.setMeasureTime(LocalDateTime.now());
        }
        return Result.success(healthDataService.saveBatch(dataList));
    }

    @Operation(summary = "更新健康数据")
    @PutMapping("/update")
    public Result<HealthData> update(HttpServletRequest request, @RequestBody HealthData healthData) {
        Result<?> g = ApiScopeHelper.requirePatientCaller(request);
        if (g != null) {
            return gateway(g);
        }
        if (healthData.getId() == null) return Result.error("数据ID不能为空");
        HealthData existing = safeHealthData(healthData.getId());
        if (existing == null) {
            return gateway(ApiScopeHelper.forbidden("数据不存在"));
        }
        if (!ApiScopeHelper.assertPatientMatches(request, existing.getPatientId())) {
            return gateway(ApiScopeHelper.forbidden("无权修改"));
        }
        return Result.success(healthDataService.update(healthData));
    }

    @Operation(summary = "根据ID查询")
    @GetMapping("/detail/{id}")
    public Result<HealthData> findById(HttpServletRequest request, @PathVariable Long id) {
        Result<?> g = ApiScopeHelper.requirePatientCaller(request);
        if (g != null) {
            return gateway(g);
        }
        HealthData hd = safeHealthData(id);
        if (hd == null) {
            return gateway(ApiScopeHelper.forbidden("数据不存在"));
        }
        if (!ApiScopeHelper.assertPatientMatches(request, hd.getPatientId())) {
            return gateway(ApiScopeHelper.forbidden("无权查看"));
        }
        return Result.success(hd);
    }

    @Operation(summary = "查询健康数据列表")
    @GetMapping("/list")
    public Result<List<HealthData>> getHealthDataList(HttpServletRequest request,
                                                      @RequestParam Long patientId,
                                                      @RequestParam(required = false) Integer dataType,
                                                      @RequestParam(defaultValue = "30") int days) {
        Result<?> gx = gatePatientParam(request, patientId);
        if (gx != null) {
            return gateway(gx);
        }
        if (days > 0) return Result.success(healthDataService.findRecentData(patientId, dataType, days));
        return Result.success(healthDataService.findByPatientIdAndDataType(patientId, dataType));
    }

    @Operation(summary = "趋势分析")
    @GetMapping("/trend")
    public Result<Object> getTrendAnalysis(HttpServletRequest request,
                                           @RequestParam Long patientId,
                                           @RequestParam Integer dataType,
                                           @RequestParam(defaultValue = "30") int days) {
        Result<?> gx = gatePatientParam(request, patientId);
        if (gx != null) {
            return gateway(gx);
        }
        return Result.success(healthDataService.getTrendAnalysis(patientId, dataType, days));
    }

    @Operation(summary = "数据对比")
    @GetMapping("/compare")
    public Result<Object> compareData(HttpServletRequest request,
                                       @RequestParam Long patientId,
                                       @RequestParam Integer dataType,
                                       @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime period1Start,
                                       @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime period1End,
                                       @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime period2Start,
                                       @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime period2End) {
        Result<?> gx = gatePatientParam(request, patientId);
        if (gx != null) {
            return gateway(gx);
        }
        return Result.success(healthDataService.compareData(patientId, dataType, period1Start, period1End, period2Start, period2End));
    }

    @Operation(summary = "查询异常数据")
    @GetMapping("/abnormal")
    public Result<List<HealthData>> getAbnormalData(HttpServletRequest request,
                                                    @RequestParam Long patientId) {
        Result<?> gx = gatePatientParam(request, patientId);
        if (gx != null) {
            return gateway(gx);
        }
        return Result.success(healthDataService.findAbnormalData(patientId));
    }

    @Operation(summary = "查询预警数据")
    @GetMapping("/alerts")
    public Result<List<HealthData>> getAlerts(HttpServletRequest request,
                                             @RequestParam Long patientId,
                                             @RequestParam(required = false) Integer riskLevel) {
        Result<?> gx = gatePatientParam(request, patientId);
        if (gx != null) {
            return gateway(gx);
        }
        return Result.success(healthDataService.getAlerts(patientId, riskLevel));
    }

    @Operation(summary = "健康数据统计")
    @GetMapping("/statistics")
    public Result<Object> getStatistics(HttpServletRequest request,
                                        @RequestParam Long patientId,
                                        @RequestParam(required = false) Integer dataType,
                                        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
                                        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        Result<?> gx = gatePatientParam(request, patientId);
        if (gx != null) {
            return gateway(gx);
        }
        return Result.success(healthDataService.getStatistics(patientId, dataType, startDate, endDate));
    }

    @Operation(summary = "健康概览")
    @GetMapping("/overview")
    public Result<Object> getHealthOverview(HttpServletRequest request,
                                            @RequestParam Long patientId) {
        Result<?> gx = gatePatientParam(request, patientId);
        if (gx != null) {
            return gateway(gx);
        }
        List<HealthData> recentData = healthDataService.findRecentData(patientId, null, 7);
        List<HealthData> abnormalData = healthDataService.findAbnormalData(patientId);
        List<HealthData> alerts = healthDataService.getAlerts(patientId, 2);
        Object statistics = healthDataService.getStatistics(patientId, null, null, null);
        Map<String, Object> overview = new HashMap<>();
        overview.put("recentDataCount", recentData.size());
        overview.put("abnormalCount", abnormalData.size());
        overview.put("alertCount", alerts.size());
        overview.put("statistics", statistics);
        overview.put("latestData", recentData.isEmpty() ? null : recentData.get(0));
        return Result.success(overview);
    }

    @Operation(summary = "删除健康数据")
    @DeleteMapping("/delete/{id}")
    public Result<String> delete(HttpServletRequest request, @PathVariable Long id) {
        Result<?> g = ApiScopeHelper.requirePatientCaller(request);
        if (g != null) {
            return gateway(g);
        }
        HealthData hd = safeHealthData(id);
        if (hd == null) {
            return gateway(ApiScopeHelper.forbidden("数据不存在"));
        }
        if (!ApiScopeHelper.assertPatientMatches(request, hd.getPatientId())) {
            return gateway(ApiScopeHelper.forbidden("无权删除"));
        }
        healthDataService.delete(id);
        return Result.success("删除成功", null);
    }

    @Operation(summary = "快速录入血压")
    @PostMapping("/entry/blood-pressure")
    public Result<Object> saveBloodPressure(HttpServletRequest request,
                                            @RequestParam Long patientId,
                                            @RequestParam BigDecimal systolic,
                                            @RequestParam BigDecimal diastolic,
                                            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime measureTime,
                                            @RequestParam(required = false) String remark) {
        Result<?> gx = gatePatientParam(request, patientId);
        if (gx != null) {
            return gateway(gx);
        }
        if (measureTime == null) measureTime = LocalDateTime.now();
        HealthData s = new HealthData();
        s.setPatientId(patientId);
        s.setDataType(1);
        s.setDataValue(systolic);
        s.setMeasureTime(measureTime);
        s.setRemark(remark);
        HealthData d = new HealthData();
        d.setPatientId(patientId);
        d.setDataType(2);
        d.setDataValue(diastolic);
        d.setMeasureTime(measureTime);
        d.setRemark(remark);
        Map<String, Object> result = new HashMap<>();
        result.put("systolic", healthDataService.save(s));
        result.put("diastolic", healthDataService.save(d));
        return Result.success(result);
    }

    @Operation(summary = "快速录入血糖")
    @PostMapping("/entry/blood-sugar")
    public Result<HealthData> saveBloodSugar(HttpServletRequest request,
                                             @RequestParam Long patientId,
                                             @RequestParam BigDecimal value,
                                             @RequestParam Integer type,
                                             @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime measureTime,
                                             @RequestParam(required = false) String remark) {
        Result<?> gx = gatePatientParam(request, patientId);
        if (gx != null) {
            return gateway(gx);
        }
        if (measureTime == null) measureTime = LocalDateTime.now();
        HealthData data = new HealthData();
        data.setPatientId(patientId);
        data.setDataType(type);
        data.setDataValue(value);
        data.setMeasureTime(measureTime);
        data.setRemark(remark);
        return Result.success(healthDataService.save(data));
    }

    private Result<?> gatePatientParam(HttpServletRequest request, Long patientId) {
        Result<?> g = ApiScopeHelper.requirePatientCaller(request);
        if (g != null) {
            return g;
        }
        if (!ApiScopeHelper.assertPatientMatches(request, patientId)) {
            return Result.forbidden("无权访问");
        }
        return null;
    }

    private HealthData safeHealthData(Long id) {
        try {
            return healthDataService.findById(id);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static <T> Result<T> gateway(Result<?> g) {
        return Result.propagate(g);
    }

    /**
     * 患者上报后触发一次实时风险评估（按最近一次上报数据口径）。
     */
    private void triggerRealtimeAssessment(Long patientId) {
        try {
            if (patientId == null) return;
            List<PatientRecord> records = patientRecordMapper.findByPatientId(patientId);
            if (records == null || records.isEmpty()) return;
            PatientRecord latestRecord = records.stream()
                    .filter(r -> r.getId() != null)
                    .max((a, b) -> {
                        LocalDateTime at = a.getUpdateTime() != null ? a.getUpdateTime() : a.getCreateTime();
                        LocalDateTime bt = b.getUpdateTime() != null ? b.getUpdateTime() : b.getCreateTime();
                        if (at == null && bt == null) return 0;
                        if (at == null) return -1;
                        if (bt == null) return 1;
                        return at.compareTo(bt);
                    })
                    .orElse(null);
            if (latestRecord == null || latestRecord.getId() == null) return;
            healthRiskAssessmentService.autoAssess(patientId, latestRecord.getId());
        } catch (Exception ignored) {
            // 录入成功优先；评估失败不回滚主流程
        }
    }
}
