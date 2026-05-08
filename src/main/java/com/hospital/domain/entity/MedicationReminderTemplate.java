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
 * 持久化实体，与表 MedicationReminderTemplate 对应（字段见 Mapper / 表结构）。
 */

@Data
@TableName("medication_reminder_template")
@JsonIgnoreProperties({"handler"})
public class MedicationReminderTemplate {

    @TableId(type = IdType.AUTO)
    /** 主键ID。 */
    private Long id;

    /** 模板名称。 */
    private String templateName;

    /** 药品名称。 */
    private String medicationName;

    /** 剂量说明。 */
    private String dosage;

    /** Cron表达式。 */
    private String cronExpression;

    /** 适用病种ID。 */
    private Long diseaseTypeId;

    /** 适用风险等级。 */
    private Integer riskLevel;

    /** 重复提醒间隔（分钟）。 */
    private Integer repeatIntervalMinutes = 30;

    /** 最大重复次数。 */
    private Integer maxRepeatCount = 3;

    /** 排序号。 */
    private Integer sortOrder = 0;

    /** 状态：1-启用，0-停用。 */
    private Integer status = 1;

    @TableField(fill = FieldFill.INSERT)
    /** 创建时间。 */
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    /** 更新时间。 */
    private LocalDateTime updateTime;
}
