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
 * 患者主数据实体。
 * 对应“身份与联系方式”维度，不直接承载病种过程信息（病程信息在 PatientRecord）。
 */
@Data
@TableName("patient")
@JsonIgnoreProperties({"handler"})
public class Patient {

    @TableId(type = IdType.AUTO)
    /** 主键ID。 */
    private Long id;

    /** 患者编号（对外展示编号，可用于登录名）。 */
    private String patientNo;

    /** 姓名。 */
    private String name;

    /** 性别：1-男，2-女。 */
    private Integer gender;

    /** 出生日期。 */
    private LocalDate birthDate;

    /** 年龄（冗余字段，便于查询与展示）。 */
    private Integer age;

    /** 身份证号（用于实名与患者账号初始化密码规则）。 */
    private String idCard;

    /** 联系电话。 */
    private String phone;

    /** 紧急联系人。 */
    private String emergencyContact;

    /** 紧急联系人电话。 */
    private String emergencyPhone;

    /** 居住地址。 */
    private String address;

    /** 职业。 */
    private String occupation;

    /** 医保类型。 */
    private String insuranceType;

    /** 医保编号。 */
    private String insuranceNo;

    /** 备注。 */
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    /** 创建时间。 */
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    /** 更新时间。 */
    private LocalDateTime updateTime;

    /** 状态：1-启用，0-停用（软删除）。 */
    private Integer status = 1;
}
