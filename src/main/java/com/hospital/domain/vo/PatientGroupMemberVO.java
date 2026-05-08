package com.hospital.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 视图/接口出参对象（VO）。
 */

@Data
public class PatientGroupMemberVO {
    /** 成员记录ID。 */
    private Long id;
    /** 分组ID。 */
    private Long groupId;

    /** 分组名称（用于患者档案展示）。 */
    private String groupName;
    /** 患者ID。 */
    private Long patientId;
    /** 患者姓名（关联查询，可为空）。 */
    private String patientName;
    /** 患者编号（关联查询）。 */
    private String patientNo;
    /** 备注。 */
    private String remark;
    /** 加入时间。 */
    private LocalDateTime joinTime;
}
