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
 * 持久化实体，与表 SysDict 对应（字段见 Mapper / 表结构）。
 */

@Data
@TableName("sys_dict")
@JsonIgnoreProperties({"handler"})
public class SysDict {

    @TableId(type = IdType.AUTO)
    /** 主键ID。 */
    private Long id;

    /** 字典类型代码。 */
    private String dictType;

    /** 字典类型名称。 */
    private String dictTypeName;

    /** 字典代码。 */
    private String dictCode;

    /** 字典值。 */
    private String dictValue;

    /** 排序值。 */
    private Integer sortOrder;

    /** 状态：1-启用，0-禁用。 */
    private Integer status = 1;

    /** 备注。 */
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    /** 创建时间。 */
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    /** 更新时间。 */
    private LocalDateTime updateTime;
}
