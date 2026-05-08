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
 * 持久化实体，与表 SysUserRole 对应（字段见 Mapper / 表结构）。
 */

@Data
@TableName("sys_user_role")
@JsonIgnoreProperties({"handler"})
public class SysUserRole {

    @TableId(type = IdType.AUTO)
    /** 主键ID。 */
    private Long id;

    /** 用户ID。 */
    private Long userId;

    @TableField(exist = false)
    /** 用户对象（仅查询回填，不落库）。 */
    private SysUser user;

    /** 角色ID。 */
    private Long roleId;

    @TableField(exist = false)
    /** 角色对象（仅查询回填，不落库）。 */
    private SysRole role;

    @TableField(fill = FieldFill.INSERT)
    /** 创建时间。 */
    private LocalDateTime createTime;
}
