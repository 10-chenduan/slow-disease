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
 * 持久化实体，与表 PatientGroupMember 对应（字段见 Mapper / 表结构）。
 */

@Data
@TableName("patient_group_member")
@JsonIgnoreProperties({"handler"})
public class PatientGroupMember {

    @TableId(type = IdType.AUTO)
    /** 主键ID。 */
    private Long id;

    /** 分组ID。 */
    private Long groupId;

    @TableField(exist = false)
    /** 分组对象（仅查询回填，不落库）。 */
    private PatientGroup patientGroup;

    /** 患者ID。 */
    private Long patientId;

    @TableField(exist = false)
    /** 患者对象（仅查询回填，不落库）。 */
    private Patient patient;

    @TableField(fill = FieldFill.INSERT)
    /** 加入时间。 */
    private LocalDateTime joinTime;

    /** 备注。 */
    private String remark;
}
