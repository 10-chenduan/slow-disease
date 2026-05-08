package com.hospital.service;



import com.hospital.domain.vo.report.ReportOverviewVO;



/**

 * 管理端数据统计报表（病种分布、随访趋势等）。

 */

public interface ReportStatisticsService {



    /**

     * @param doctorId       为空表示全平台（管理员）；医生登录时可传其 doctorId 仅看自己数据

     * @param trendMonths    随访趋势覆盖最近几个月（含当月）

     * @param diseaseTypeId  可选，按档案关联病种维度过滤统计口径

     */

    ReportOverviewVO getOverview(Long doctorId, int trendMonths, Long diseaseTypeId);

}

