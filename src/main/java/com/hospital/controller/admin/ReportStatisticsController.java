package com.hospital.controller.admin;

import com.hospital.common.response.Result;
import com.hospital.domain.vo.report.ReportOverviewVO;
import com.hospital.service.ReportStatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.hospital.common.security.ApiScopeHelper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 数据统计报表接口（实时汇总）。
 */
@Slf4j
@RestController
@RequestMapping("/admin/report")
@Tag(name = "数据统计报表", description = "管理端数据统计总览（任务完成率趋势、按月去重中高风险人数、用药依从分布等实时汇总）")
@SecurityRequirement(name = "JWT令牌")
public class ReportStatisticsController {

    @Autowired
    private ReportStatisticsService reportStatisticsService;

    @Operation(summary = "数据统计总览", description = "仅主任医生（科室主任）账号可查看全院维度统计")
    @GetMapping("/overview")
    public Result<ReportOverviewVO> overview(
            HttpServletRequest request,
            @Parameter(description = "责任医生ID，不传则统计全部（管理员视角）")
            @RequestParam(required = false) Long doctorId,
            @Parameter(description = "随访趋势月数，默认12，最大36")
            @RequestParam(required = false, defaultValue = "12") Integer trendMonths,
            @Parameter(description = "疾病类型ID（按患者档案病种筛选统计口径），不传表示全部")
            @RequestParam(required = false) Long diseaseTypeId) {
        Result<?> denied = ApiScopeHelper.requireAdminCaller(request);
        if (denied != null) {
            return Result.propagate(denied);
        }
        int m = trendMonths != null ? trendMonths : 12;
        Long scoped = ApiScopeHelper.resolveDoctorScopeFilter(request, doctorId);
        return Result.success(reportStatisticsService.getOverview(scoped, m, diseaseTypeId));
    }
}
