package com.hospital.domain.vo.report;



import lombok.Data;



import java.util.ArrayList;

import java.util.List;



/**

 * 管理端「数据统计」全局看板：与工作台（单点 KPI/列表）、健康数据监控（单患者指标曲线）互补。

 */

@Data

public class ReportOverviewVO {



    private int trendMonths;



    /**

     * 康复训练类任务（task_type=3）按月完成率。

     *

     * @see ReportStatisticsServiceImpl#getOverview

     */

    private List<MonthlyRatePointVO> rehabTaskCompletionTrend = new ArrayList<>();



    /**

     * 随访类任务（医生计划生成、task_type≠3）按月完成率（患者执行项闭环比例）。

     */

    private List<MonthlyRatePointVO> routineFollowCompletionTrend = new ArrayList<>();



    /**

     * 随访计划执行率：当月随访记录次数 / 当月计划类随访任务总数（分母为非取消任务口径，与随访任务同源）。

     */

    private List<MonthlyRatePointVO> followUpPlanExecutionTrend = new ArrayList<>();



    /** 用药提醒确认率（确认闭环 / 区间内已发送实例总数），按月。 */

    private List<MonthlyRatePointVO> medicationReminderCompletionTrend = new ArrayList<>();



    /**

     * 中高风险（overall_risk_level≥2）评估按月去重患者数。

     */

    private List<MonthlyCountPointVO> highRiskPatientTrend = new ArrayList<>();



    /**

     * 全体任务口径下患者依从性人数分布（近 30 天，按每名患者在该窗内任务的平均完成率分档）。

     */

    private List<NamedSliceVO> patientTaskAdherenceDistribution = new ArrayList<>();



    /** 不良事件堆叠柱状图（当前无结构化事件来源时占位为 0，便于前端联调样式）。 */

    private List<MonthlyAdverseEventPointVO> adverseEventMonthly = new ArrayList<>();

}

