package com.hospital.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 患者端展示用：提醒实例（包含规则的药品信息）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicationReminderInstanceDTO {
    /** 提醒实例ID。 */
    private Long instanceId;
    /** 提醒周期ID（同一周期多次提醒共享）。 */
    private String cycleId;
    /** 患者ID。 */
    private Long patientId;
    /** 规则ID。 */
    private Long ruleId;

    /** 药品名称。 */
    private String medicationName;
    /** 剂量说明。 */
    private String dosage;

    /** 计划触发时间。 */
    private LocalDateTime dueTime;
    /** 实际发送时间。 */
    private LocalDateTime sentTime;
    /** 提醒状态：1待处理，2已确认服药，3超时等。 */
    private Integer remindStatus;
    /** 服药结果：1已服药，0未服药。 */
    private Integer takenResult;
    /** 患者提交反馈时间。 */
    private LocalDateTime patientSubmitTime;

    /** 提醒尝试序号（0/1/2...）。 */
    private Integer attemptIndex;
}

