package com.hospital.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 患者健康数据实体：存储患者自主上报或设备采集的指标值。
 */

@Data
@TableName("health_data")
@JsonIgnoreProperties({"handler"})
public class HealthData {

    @TableId(type = IdType.AUTO)
    /** 主键ID。 */
    private Long id;

    /** 患者ID。 */
    private Long patientId;

    @TableField(exist = false)
    /** 患者对象（仅查询回填，不落库）。 */
    private Patient patient;

    /** 指标类型（如血压/血糖/心率，具体编码见业务字典）。 */
    private Integer dataType;

    /** 指标值。 */
    private BigDecimal dataValue;

    /** 单位（mmHg、mmol/L 等）。 */
    private String unit;

    /** 测量时间。 */
    private LocalDateTime measureTime;

    /** 测量场景（空腹/餐后/晨起等）。 */
    private String measureScene;

    /** 正常性判断：1-正常，2/3/4-不同异常等级。 */
    private Integer isNormal;

    /** 风险等级（供后续评估或看板快速过滤）。 */
    private Integer riskLevel;

    /** 备注。 */
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    /** 创建时间。 */
    private LocalDateTime createTime;
}
