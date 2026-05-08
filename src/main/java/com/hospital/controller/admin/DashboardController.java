package com.hospital.controller.admin;

import com.hospital.common.response.Result;
import com.hospital.domain.vo.DashboardStatisticsVO;
import com.hospital.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hospital.common.security.ApiScopeHelper;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 工作台统计控制器
 */
@Slf4j
@RestController
@RequestMapping("/admin/dashboard")
@Tag(name = "工作台", description = "管理端工作台统计数据接口")
@SecurityRequirement(name = "JWT令牌")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;
    
    /**
     * 获取工作台统计数据
     */
    @Operation(summary = "获取工作台统计数据", description = "获取管理端工作台的各项统计数据，包括患者总数、档案数、随访记录数等")
    @GetMapping("/statistics")
    public Result<DashboardStatisticsVO> getStatistics(HttpServletRequest request) {
        Long scope = ApiScopeHelper.resolveDoctorScopeFilter(request, null);
        return Result.success(dashboardService.getStatistics(scope));
    }
}

