package com.hospital.domain.query;

import lombok.Data;

/**
 * 请求入参或查询条件封装。
 */

@Data
public class PatientGroupParam {
    /** 分组ID（更新时必填）。 */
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
    /** 状态：1-启用，0-停用。 */
    private Integer status;
}
