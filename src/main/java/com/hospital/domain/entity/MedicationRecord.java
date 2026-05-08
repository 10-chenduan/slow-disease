package com.hospital.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 持久化实体，与表 MedicationRecord 对应（字段见 Mapper / 表结构）。
 */

@Data
@TableName("medication_record")
@JsonIgnoreProperties({"handler"})
public class MedicationRecord {

    @TableId(type = IdType.AUTO)
    /** 主键ID。 */
    private Long id;

    /** 关联随访记录ID。 */
    private Long followUpRecordId;

    @TableField(exist = false)
    /** 随访记录对象（仅查询回填，不落库）。 */
    private FollowUpRecord followUpRecord;

    /** 药品名称。 */
    private String medicationName;

    /** 规格。 */
    private String specification;

    /** 剂量/用法描述。 */
    private String dosage;

    /** 频次描述。 */
    private String frequency;

    /** 用药开始日期。 */
    private LocalDate startDate;

    /** 用药结束日期。 */
    private LocalDate endDate;

    /** 用药状态（按业务字典约定）。 */
    private Integer medicationStatus = 1;

    /** 是否长期用药：1-是，0-否。 */
    private Integer isLongTerm = 0;

    /** 依从性评分/等级。 */
    private Integer compliance;

    /** 不良反应描述。 */
    private String adverseReaction;

    @TableField(fill = FieldFill.INSERT)
    /** 创建时间。 */
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    /** 更新时间。 */
    private LocalDateTime updateTime;

    /** 备注。 */
    private String remark;
}
