package com.hospital.controller.admin;

import com.hospital.common.response.Result;
import com.hospital.domain.entity.HealthData;
import com.hospital.service.HealthDataService;
import com.hospital.service.PatientRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 健康数据管理控制器（管理端）
 */
@Slf4j
@RestController
@RequestMapping("/admin/health-data")
@Tag(name = "健康数据管理", description = "管理端健康数据接口")
@SecurityRequirement(name = "JWT令牌")
public class HealthDataController {
    
    @Autowired
    private HealthDataService healthDataService;

    @Autowired
    private PatientRecordService patientRecordService;
    
    /** 保存单条健康数据。 */
    @Operation(summary = "保存健康数据")
    @PostMapping
    public Result<HealthData> save(
            @Parameter(description = "健康数据", required = true) @RequestBody HealthData healthData) {
        return Result.success(healthDataService.save(healthData));
    }
    
    /** 批量保存健康数据。 */
    @Operation(summary = "批量保存健康数据")
    @PostMapping("/batch")
    public Result<List<HealthData>> saveBatch(
            @Parameter(description = "健康数据列表", required = true) @RequestBody List<HealthData> dataList) {
        dataList.forEach(healthDataService::save);
        return Result.success(dataList);
    }
    
    /** 查询患者健康数据（可按类型过滤）。 */
    @Operation(summary = "查询患者健康数据")
    @GetMapping("/patient/{patientId}")
    public Result<List<HealthData>> findByPatientId(
            @Parameter(description = "患者ID", required = true, example = "1") @PathVariable Long patientId,
            @Parameter(description = "数据类型", example = "1") @RequestParam(required = false) Integer dataType) {
        return Result.success(healthDataService.findByPatientIdAndDataType(patientId, dataType));
    }
    
    /** 查询指定时间范围的趋势数据。 */
    @Operation(summary = "查询时间范围健康数据")
    @GetMapping("/patient/{patientId}/trend")
    public Result<List<HealthData>> getTrendData(
            @PathVariable Long patientId,
            @RequestParam Integer dataType,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        return Result.success(healthDataService.findByTimeRange(patientId, dataType, startTime, endTime));
    }
    
    /** 查询患者异常健康数据。 */
    @Operation(summary = "查询异常健康数据")
    @GetMapping("/patient/{patientId}/abnormal")
    public Result<List<HealthData>> getAbnormalData(
            @Parameter(description = "患者ID", required = true, example = "1") @PathVariable Long patientId) {
        return Result.success(healthDataService.findAbnormalData(patientId));
    }
    
    /** 获取健康数据统计。 */
    @Operation(summary = "统计健康数据")
    @GetMapping("/statistics")
    public Result<Object> getStatistics(
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) Integer dataType,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return Result.success(healthDataService.getStatistics(patientId, dataType, startDate, endDate));
    }
    
    /** 获取趋势分析结果（医护端查看某患者单指标趋势；可传 forDoctorId 校验是否主治医生）。 */
    @Operation(summary = "健康数据趋势分析")
    @GetMapping("/patient/{patientId}/trend-analysis")
    public Result<Object> getTrendAnalysis(
            @PathVariable Long patientId,
            @RequestParam Integer dataType,
            @RequestParam(defaultValue = "30") int days,
            @RequestParam(required = false) Long forDoctorId) {
        if (forDoctorId != null) {
            long n = patientRecordService.findPage(patientId, forDoctorId, null, null, 1, 1).getTotalElements();
            if (n == 0) {
                return Result.error(Result.CODE_BAD_REQUEST, "该患者不在您名下，无法查看其健康趋势");
            }
        }
        return Result.success(healthDataService.getTrendAnalysis(patientId, dataType, days));
    }
    
    /** 获取预警数据。 */
    @Operation(summary = "获取预警数据")
    @GetMapping("/patient/{patientId}/alerts")
    public Result<List<HealthData>> getAlerts(
            @PathVariable Long patientId,
            @RequestParam(required = false) Integer riskLevel) {
        return Result.success(healthDataService.getAlerts(patientId, riskLevel));
    }
    
    /** 对比两个时间区间的数据。 */
    @Operation(summary = "健康数据对比")
    @GetMapping("/patient/{patientId}/compare")
    public Result<Object> compareData(
            @PathVariable Long patientId,
            @RequestParam Integer dataType,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime period1Start,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime period1End,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime period2Start,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime period2End) {
        return Result.success(healthDataService.compareData(patientId, dataType, 
                period1Start, period1End, period2Start, period2End));
    }
    
    /** 按ID查询健康数据详情。 */
    @Operation(summary = "根据ID查询健康数据")
    @GetMapping("/{id}")
    public Result<HealthData> findById(
            @Parameter(description = "健康数据ID", required = true, example = "1") @PathVariable Long id) {
        return Result.success(healthDataService.findById(id));
    }
    
    /** 更新健康数据。 */
    @Operation(summary = "更新健康数据")
    @PutMapping
    public Result<HealthData> update(
            @Parameter(description = "健康数据", required = true) @RequestBody HealthData healthData) {
        return Result.success(healthDataService.update(healthData));
    }
    
    /** 分页查询健康数据。 */
    @Operation(summary = "分页查询健康数据")
    @GetMapping("/page")
    public Result<org.springframework.data.domain.Page<HealthData>> findPage(
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) Integer dataType,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(healthDataService.findPage(patientId, dataType, startDate, endDate, page, size));
    }
    
    /** 删除健康数据。 */
    @Operation(summary = "删除健康数据")
    @DeleteMapping("/{id}")
    public Result<String> delete(
            @Parameter(description = "健康数据ID", required = true, example = "1") @PathVariable Long id) {
        healthDataService.delete(id);
        return Result.success("删除成功");
    }
}

