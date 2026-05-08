package com.hospital.domain.dto;

import lombok.Data;

/**
 * 按疾病大类汇总活跃档案。
 */
@Data
public class CategoryStatDTO {
    private String categoryName;
    private Long recordCount;
    /** 大类下病种名称列表（顿号分隔）。 */
    private String diseaseNames;
}
