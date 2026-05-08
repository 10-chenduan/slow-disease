package com.hospital.domain.vo;

import lombok.Data;

/**
 * 视图/接口出参对象（VO）。
 */

@Data
public class PatientGroupVO {
    /** 分组ID。 */
    private Long id;
    /** 分组名称。 */
    private String groupName;
    /** 分组描述。 */
    private String description;
    /** 分组类型：1按病种，2按风险，3按医生，4自定义。 */
    private Integer groupType;
    /** 创建医生ID。 */
    private Long doctorId;
    /** 分组颜色。 */
    private String color;
    /** 患者数量。 */
    private Integer patientCount;
    /** 状态：1-启用，0-停用。 */
    private Integer status;
}
