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
 * 持久化实体，与表 Doctor 对应（字段见 Mapper / 表结构）。
 */

@Data
@TableName("doctor")
@JsonIgnoreProperties({"handler"})
public class Doctor {

    @TableId(type = IdType.AUTO)
    /** 主键ID。 */
    private Long id;

    /** 医生工号。 */
    private String doctorNo;

    /** 医生姓名。 */
    private String name;

    /** 性别：1-男，2-女。 */
    private Integer gender;

    /** 职称。 */
    private String title;

    /** 所属科室。 */
    private String department;

    /** 联系电话。 */
    private String phone;

    /** 邮箱。 */
    private String email;

    /** 专长/擅长方向。 */
    private String specialty;

    @TableField(fill = FieldFill.INSERT)
    /** 创建时间。 */
    private LocalDateTime createTime;

    /** 状态：1-启用，0-停用。 */
    private Integer status = 1;
}
