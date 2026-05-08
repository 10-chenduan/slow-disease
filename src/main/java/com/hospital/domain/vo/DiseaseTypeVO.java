package com.hospital.domain.vo;

import lombok.Data;

/**
 * 视图/接口出参对象（VO）。
 */

@Data
public class DiseaseTypeVO {
    /** 病种ID。 */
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
