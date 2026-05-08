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
 * 持久化实体，与表 PatientGroup 对应（字段见 Mapper / 表结构）。
 */

@Data
@TableName("patient_group")
@JsonIgnoreProperties({"handler"})
public class PatientGroup {

    @TableId(type = IdType.AUTO)
    /** 主键ID。 */
    private Long id;

    /** 分组名称。 */
    private String groupName;

    /** 分组描述。 */
    private String description;

    /** 分组类型：1按病种，2按风险，3按医生，4自定义。 */
    private Integer groupType = 4;

    /** 创建医生ID。 */
    private Long doctorId;

    @TableField(exist = false)
    /** 医生对象（仅查询回填，不落库）。 */
    private Doctor doctor;

    /** 分组颜色（前端展示用）。 */
    private String color = "#409EFF";

    /** 患者数量（冗余统计字段）。 */
    private Integer patientCount = 0;

    /** 状态：1-启用，0-停用。 */
    private Integer status = 1;

    @TableField(fill = FieldFill.INSERT)
    /** 创建时间。 */
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    /** 更新时间。 */
    private LocalDateTime updateTime;
}
