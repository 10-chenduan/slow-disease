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
 * 患者档案实体（患者与病种、责任医生、随访节奏的核心关联）。
 */
@Data
@TableName("patient_record")
@JsonIgnoreProperties({"handler"})
public class PatientRecord {

    @TableId(type = IdType.AUTO)
    /** 主键ID。 */
    private Long id;

    /** 关联患者主表ID。 */
    private Long patientId;

    /** 仅查询回填，不落库。 */
    @TableField(exist = false)
    private Patient patient;

    /** 病种ID。 */
    private Long diseaseTypeId;

    @TableField(exist = false)
    /** 病种对象（仅查询回填，不落库）。 */
    private DiseaseType diseaseType;

    /** 责任医生ID。 */
    private Long doctorId;

    @TableField(exist = false)
    /** 医生对象（仅查询回填，不落库）。 */
    private Doctor doctor;

    /** 确诊日期。 */
    private LocalDate diagnosisDate;

    /** 病情描述。 */
    private String conditionDescription;

    /** 初诊症状。 */
    private String initialSymptoms;

    /** 家族病史。 */
    private String familyHistory;

    /** 过敏史。 */
    private String allergyHistory;

    /** 档案状态：1-随访中，2-结案等（按业务枚举扩展）。 */
    private Integer recordStatus = 1;

    /** 下次随访日期（用于生成待办与到期提醒）。 */
    private LocalDate nextFollowUpDate;

    /** 随访频率（天）。 */
    private Integer followUpFrequency;

    @TableField(fill = FieldFill.INSERT)
    /** 创建时间。 */
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    /** 更新时间。 */
    private LocalDateTime updateTime;

    /** 备注。 */
    private String remark;
}
