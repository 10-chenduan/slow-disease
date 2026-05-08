package com.hospital.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 持久化实体，与表 HealthIndicator 对应（字段见 Mapper / 表结构）。
 */

@Data
@TableName("health_indicator")
@JsonIgnoreProperties({"handler"})
public class HealthIndicator {

    @TableId(type = IdType.AUTO)
    /** 主键ID。 */
    private Long id;

    /** 关联随访记录ID。 */
    private Long followUpRecordId;

    @TableField(exist = false)
    /** 随访记录对象（仅查询回填，不落库）。 */
    private FollowUpRecord followUpRecord;

    /** 记录日期。 */
    private LocalDate recordDate;

    /** 指标类型（按业务字典约定）。 */
    private Integer indicatorType;

    /** 指标名称。 */
    private String indicatorName;

    /** 指标值。 */
    private BigDecimal indicatorValue;

    /** 单位。 */
    private String unit;

    /** 是否正常：1-正常，其他值表示异常等级。 */
    private Integer isNormal;

    /** 参考范围。 */
    private String referenceRange;

    /** 测量时间文本（原始录入格式）。 */
    private String measureTime;

    @TableField(fill = FieldFill.INSERT)
    /** 创建时间。 */
    private LocalDateTime createTime;

    /** 备注。 */
    private String remark;
}
