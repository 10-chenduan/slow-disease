package com.hospital.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 健康风险评估实体：保存一次评估任务输出的风险画像与建议。
 */

@Data
@TableName("health_risk_assessment")
@JsonIgnoreProperties({"handler"})
public class HealthRiskAssessment {

    @TableId(type = IdType.AUTO)
    /** 主键ID。 */
    private Long id;

    /** 患者ID。 */
    private Long patientId;

    @TableField(exist = false)
    /** 患者对象（仅查询回填，不落库）。 */
    private Patient patient;

    /** 患者档案ID。 */
    private Long patientRecordId;

    @TableField(exist = false)
    /** 患者档案对象（仅查询回填，不落库）。 */
    private PatientRecord patientRecord;

    /** 评估日期。 */
    private LocalDate assessmentDate;

    /** 评估类型：1-自动评估，2-人工评估（可扩展）。 */
    private Integer assessmentType = 1;

    /** 总体风险等级（通常 1-低、2-中、3-高、4-极高）。 */
    private Integer overallRiskLevel;

    /** 综合风险分（用于排序与趋势观察）。 */
    private BigDecimal riskScore;

    /** 血压风险等级。 */
    private Integer bloodPressureRisk;

    /** 血糖风险等级。 */
    private Integer bloodSugarRisk;

    /** 体重风险等级。 */
    private Integer weightRisk;

    /** 用药依从性风险等级。 */
    private Integer medicationComplianceRisk;

    /** 主要风险因素。 */
    private String mainRiskFactors;

    /** 评估结果摘要。 */
    private String assessmentResult;

    /** 干预建议。 */
    private String recommendations;

    /** 医生ID。 */
    private Long doctorId;

    @TableField(exist = false)
    /** 医生对象（仅查询回填，不落库）。 */
    private Doctor doctor;

    /** 是否已生成报告：0-否，1-是。 */
    private Integer reportGenerated = 0;

    @TableField(fill = FieldFill.INSERT)
    /** 创建时间。 */
    private LocalDateTime createTime;
}
