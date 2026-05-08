package com.hospital.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用药提醒实例实体：由规则派生出的“某次提醒事件”。
 */

@Data
@TableName("medication_reminder_instance")
@JsonIgnoreProperties({"handler"})
public class MedicationReminderInstance {

    @TableId(type = IdType.AUTO)
    /** 主键ID。 */
    private Long id;

    /** 规则ID（来源模板/规则）。 */
    private Long ruleId;

    /** 患者ID。 */
    private Long patientId;

    /** 周期ID（同一用药周期内多次提醒共享该标识）。 */
    private String cycleId;

    /** 第几次提醒尝试（0/1/2...），用于重试与幂等。 */
    private Integer attemptIndex;

    /** 计划触发时间。 */
    private LocalDateTime dueTime;

    /** 实际发送时间。 */
    private LocalDateTime sentTime;

    /** 提醒状态：1-待处理，2-已确认服药，3-超时等（按业务枚举扩展）。 */
    private Integer remindStatus = 1;

    /** 服药结果（由患者提交）。 */
    private Integer takenResult;

    /** 患者提交时间。 */
    private LocalDateTime patientSubmitTime;

    @TableField(fill = FieldFill.INSERT)
    /** 创建时间。 */
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    /** 更新时间。 */
    private LocalDateTime updateTime;
}
