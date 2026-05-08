package com.hospital.domain.dto;

import lombok.Data;

import java.util.List;

/**
 * 医护/管理员为患者手动下发用药提醒实例（与调度生成的实例结构一致，走同一闭环流程）。
 */
@Data
public class MedicationReminderManualDispatchRequest {

    /** 患者主键；与 {@link #patientNo} 至少填其一。 */
    private Long patientId;

    /** 患者编号（如 P2024001）；当 patientId 为空时解析。 */
    private String patientNo;

    /**
     * 要下发的条目；为空时自动根据患者<strong>第一条档案的病种</strong> + <strong>当前登录医生</strong>
     * 从<strong>启用中</strong>规则里至多选 5 条生成计划时间错开的演示实例。
     */
    private List<MedicationReminderManualItemDTO> items;
}
