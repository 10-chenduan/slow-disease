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
 * 持久化实体，与表 FollowUpTask 对应（字段见 Mapper / 表结构）。
 */

@Data
@TableName("follow_up_task")
@JsonIgnoreProperties({"handler"})
public class FollowUpTask {

    @TableId(type = IdType.AUTO)
    /** 主键ID。 */
    private Long id;

    /** 随访计划ID。 */
    private Long followUpPlanId;

    @TableField(exist = false)
    /** 随访计划对象（仅查询回填，不落库）。 */
    private FollowUpPlan followUpPlan;

    /** 患者档案ID。 */
    private Long patientRecordId;

    /** 任务日期。 */
    private LocalDate taskDate;

    /** 任务类型（按业务字典约定）。 */
    private Integer taskType;

    /** 执行医生ID。 */
    private Long doctorId;

    @TableField(exist = false)
    /** 医生对象（仅查询回填，不落库）。 */
    private Doctor doctor;

    /** 任务状态：1-待执行等。 */
    private Integer taskStatus = 1;

    /** 优先级（数值越大优先级越高）。 */
    private Integer priority = 2;

    /** 任务描述。 */
    private String description;

    /** 关联随访记录ID（执行完成后回填）。 */
    private Long followUpRecordId;

    /** 申请状态：1待审核、2通过、3拒绝、4无需审核。 */
    private Integer applyStatus = 4;

    /** 患者确认状态：1待确认、2已确认、3已拒绝。 */
    private Integer patientConfirmStatus;

    /** 申请原因。 */
    private String applyReason;

    /** 患者确认时间。 */
    private LocalDateTime patientConfirmTime;

    /** 患者拒绝原因。 */
    private String patientRejectReason;

    /** 患者评价。 */
    private String patientEvaluation;

    /** 评价分数。 */
    private Integer evaluationScore;

    @TableField(fill = FieldFill.INSERT)
    /** 创建时间。 */
    private LocalDateTime createTime;

    /** 完成时间。 */
    private LocalDateTime completeTime;
}
