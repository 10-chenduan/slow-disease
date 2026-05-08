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
 * 持久化实体，与表 DiseaseType 对应（字段见 Mapper / 表结构）。
 */

@Data
@TableName("disease_type")
@JsonIgnoreProperties({"handler"})
public class DiseaseType {

    @TableId(type = IdType.AUTO)
    /** 主键ID。 */
    private Long id;

    /** 疾病编码。 */
    private String diseaseCode;

    /** 疾病名称。 */
    private String diseaseName;

    /** 疾病分类。 */
    private String category;

    /** 描述说明。 */
    private String description;

    @TableField(fill = FieldFill.INSERT)
    /** 创建时间。 */
    private LocalDateTime createTime;

    /** 状态：1-启用，0-停用。 */
    private Integer status = 1;
}
