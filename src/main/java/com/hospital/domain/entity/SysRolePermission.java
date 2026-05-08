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
 * 持久化实体，与表 SysRolePermission 对应（字段见 Mapper / 表结构）。
 */

@Data
@TableName("sys_role_permission")
@JsonIgnoreProperties({"handler"})
public class SysRolePermission {

    @TableId(type = IdType.AUTO)
    /** 主键ID。 */
    private Long id;

    /** 角色ID。 */
    private Long roleId;

    @TableField(exist = false)
    /** 角色对象（仅查询回填，不落库）。 */
    private SysRole role;

    /** 权限ID。 */
    private Long permissionId;

    @TableField(exist = false)
    /** 权限对象（仅查询回填，不落库）。 */
    private SysPermission permission;

    @TableField(fill = FieldFill.INSERT)
    /** 创建时间。 */
    private LocalDateTime createTime;
}
