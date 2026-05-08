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
 * 随访记录实体：每一次实际随访执行后的医疗记录快照。
 */

@Data
@TableName("follow_up_record")
@JsonIgnoreProperties({"handler"})
public class FollowUpRecord {

    @TableId(type = IdType.AUTO)
    /** 主键ID。 */
    private Long id;

    /** 患者档案ID。 */
    private Long patientRecordId;

    @TableField(exist = false)
    /** 患者档案对象（仅查询回填，不落库）。 */
    private PatientRecord patientRecord;

    /** 随访日期。 */
    private LocalDate followUpDate;

    /** 随访方式（电话/门诊/上门等）。 */
    private Integer followUpMethod;

    /** 医生ID。 */
    private Long doctorId;

    @TableField(exist = false)
    /** 医生对象（仅查询回填，不落库）。 */
    private Doctor doctor;

    /** 主诉。 */
    private String chiefComplaint;

    /** 现病史。 */
    private String presentIllness;

    /** 体格检查。 */
    private String physicalExamination;

    /** 辅助检查。 */
    private String auxiliaryExamination;

    /** 诊断结论。 */
    private String diagnosis;

    /** 治疗方案。 */
    private String treatmentPlan;

    /** 医嘱。 */
    private String medicalAdvice;

    /** 生活方式指导。 */
    private String lifestyleGuidance;

    /** 下次建议随访日期（可回写档案 nextFollowUpDate）。 */
    private LocalDate nextFollowUpDate;

    /** 随访结果（改善/稳定/恶化等）。 */
    private Integer followUpResult;

    @TableField(fill = FieldFill.INSERT)
    /** 创建时间。 */
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    /** 更新时间。 */
    private LocalDateTime updateTime;

    /** 备注。 */
    private String remark;
}
