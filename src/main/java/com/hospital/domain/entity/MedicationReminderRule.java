package com.hospital.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 持久化实体，与表 MedicationReminderRule 对应（字段见 Mapper / 表结构）。
 */

@Data
@TableName("medication_reminder_rule")
@JsonIgnoreProperties({"handler"})
public class MedicationReminderRule {

    @TableId(type = IdType.AUTO)
    /** 主键ID。 */
    private Long id;

    /** 创建医生ID。 */
    private Long doctorId;

    /** 规则名称。 */
    private String ruleName;

    /** Cron表达式。 */
    private String cronExpression;

    /** 药品名称。 */
    private String medicationName;

    /** 剂量说明。 */
    private String dosage;

    /** 适用病种ID。 */
    private Long diseaseTypeId;

    /** 适用最小年龄。 */
    private Integer minAge;

    /** 适用最大年龄。 */
    private Integer maxAge;

    /** 适用风险等级。 */
    private Integer riskLevel;

    /** 适用患者分组ID。 */
    private Long patientGroupId;

    /** 重复提醒间隔（分钟）。 */
    private Integer repeatIntervalMinutes = 30;

    /** 最大重复次数。 */
    private Integer maxRepeatCount = 3;

    /** 状态：1-启用，0-停用。 */
    private Integer status = 1;

    /** 生效开始日期。 */
    private LocalDate startDate;

    /** 生效结束日期。 */
    private LocalDate endDate;

    /** 下次触发时间。 */
    private LocalDateTime nextFireTime;

    @TableField(fill = FieldFill.INSERT)
    /** 创建时间。 */
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    /** 更新时间。 */
    private LocalDateTime updateTime;
}
