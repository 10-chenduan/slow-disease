package com.hospital.domain.query;

import lombok.Data;

/**
 * 请求入参或查询条件封装。
 */

@Data
public class DiseaseTypeParam {
    /** 病种ID（更新时必填）。 */
    private Long id;
    /** 病种编码。 */
    private String diseaseCode;
    /** 病种名称。 */
    private String diseaseName;
    /** 病种分类。 */
    private String category;
    /** 病种描述。 */
    private String description;
    /** 状态：1-启用，0-停用。 */
    private Integer status;
}
