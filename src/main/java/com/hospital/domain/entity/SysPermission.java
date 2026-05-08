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
 * 持久化实体，与表 SysPermission 对应（字段见 Mapper / 表结构）。
 */

@Data
@TableName("sys_permission")
@JsonIgnoreProperties({"handler"})
public class SysPermission {

    @TableId(type = IdType.AUTO)
    /** 主键ID。 */
    private Long id;

    /** 权限代码（如 patient:view）。 */
    private String permissionCode;

    /** 权限名称。 */
    private String permissionName;

    /** 权限类型：1-菜单，2-按钮，3-接口。 */
    private Integer permissionType;

    /** 权限路径（菜单路径或接口路径）。 */
    private String permissionPath;

    /** 父权限ID。 */
    private Long parentId;

    /** 排序值。 */
    private Integer sortOrder;

    /** 状态：1-启用，0-禁用。 */
    private Integer status = 1;

    @TableField(fill = FieldFill.INSERT)
    /** 创建时间。 */
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    /** 更新时间。 */
    private LocalDateTime updateTime;
}
