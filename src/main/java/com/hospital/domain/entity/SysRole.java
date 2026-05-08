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
 * 持久化实体，与表 SysRole 对应（字段见 Mapper / 表结构）。
 */

@Data
@TableName("sys_role")
@JsonIgnoreProperties({"handler"})
public class SysRole {

    @TableId(type = IdType.AUTO)
    /** 主键ID。 */
    private Long id;

    /** 角色代码（如 admin/doctor/patient）。 */
    private String roleCode;

    /** 角色名称。 */
    private String roleName;

    /** 角色描述。 */
    private String description;

    /** 状态：1-启用，0-禁用。 */
    private Integer status = 1;

    @TableField(fill = FieldFill.INSERT)
    /** 创建时间。 */
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    /** 更新时间。 */
    private LocalDateTime updateTime;
}
