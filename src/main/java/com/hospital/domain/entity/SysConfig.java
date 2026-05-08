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
 * 持久化实体，与表 SysConfig 对应（字段见 Mapper / 表结构）。
 */

@Data
@TableName("sys_config")
@JsonIgnoreProperties({"handler"})
public class SysConfig {

    @TableId(type = IdType.AUTO)
    /** 主键ID。 */
    private Long id;

    /** 配置键。 */
    private String configKey;

    /** 配置值。 */
    private String configValue;

    /** 配置名称。 */
    private String configName;

    /** 配置描述。 */
    private String description;

    /** 配置类型：1-字符串，2-数字，3-布尔，4-JSON。 */
    private Integer configType = 1;

    /** 状态：1-启用，0-禁用。 */
    private Integer status = 1;

    @TableField(fill = FieldFill.INSERT)
    /** 创建时间。 */
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    /** 更新时间。 */
    private LocalDateTime updateTime;
}
