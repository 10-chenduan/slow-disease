package com.hospital.domain.vo;

import lombok.Data;

@Data
public class DashboardStatisticsVO {
    /** 总患者数（启用状态）。 */
    private Long totalPatients;
    /** 活跃档案数（随访中）。 */
    private Long activeRecords;
    /** 近期需随访人数。 */
    private Long needFollowUp;
    /** 高风险患者数。 */
    private Long highRiskPatients;
    /** 启用中的用药提醒规则数 */
    private Long activeMedicationRules;
    /** 待患者回传/未闭环的提醒实例数（remindStatus=1） */
    private Long pendingMedicationReminders;
    /** 本月已完成随访数。 */
    private Long monthFollowUps;
    /** 待执行任务数。 */
    private Long pendingTasks;
}
