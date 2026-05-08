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
 * 随访计划实体：描述“未来一段时间如何随访”的模板化计划。
 */

@Data
@TableName("follow_up_plan")
@JsonIgnoreProperties({"handler"})
public class FollowUpPlan {

    @TableId(type = IdType.AUTO)
    /** 主键ID。 */
    private Long id;

    /** 患者档案ID。 */
    private Long patientRecordId;

    @TableField(exist = false)
    /** 患者档案对象（仅查询回填，不落库）。 */
    private PatientRecord patientRecord;

    /** 计划名称（列表展示主字段）。 */
    private String planName;

    /** 计划类型（如电话/门诊/上门，具体枚举由业务约定）。 */
    private Integer planType;

    /** 计划开始日期。 */
    private LocalDate startDate;

    /** 计划结束日期。 */
    private LocalDate endDate;

    /** 频率（与 cronExpression 二选一或组合使用）。 */
    private Integer frequency;

    /** 复杂周期表达式（高级排程场景）。 */
    private String cronExpression;

    /** 下次随访日期。 */
    private LocalDate nextFollowUpDate;

    /** 负责医生ID。 */
    private Long doctorId;

    @TableField(exist = false)
    /** 医生对象（仅查询回填，不落库）。 */
    private Doctor doctor;

    /** 计划状态：1-启用，0-停用。 */
    private Integer planStatus = 1;

    /** 是否自动生成任务：1-是，0-否。 */
    private Integer autoGenerateTask = 1;

    /** 计划说明。 */
    private String description;

    @TableField(fill = FieldFill.INSERT)
    /** 创建时间。 */
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    /** 更新时间。 */
    private LocalDateTime updateTime;
}
