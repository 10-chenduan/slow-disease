package com.hospital.service;

import com.hospital.domain.vo.DashboardStatisticsVO;

/**
 * 业务服务：DashboardService，供 Controller 调用。
 */

public interface DashboardService {
    /**
     * 工作台统计。
     *
     * @param scopedDoctorBizId 非空时统计该责任医生所辖范围；{@code null} 表示管理员全院视角。
     */
    DashboardStatisticsVO getStatistics(Long scopedDoctorBizId);
}
