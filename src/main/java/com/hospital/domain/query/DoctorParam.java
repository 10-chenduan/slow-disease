package com.hospital.domain.query;

import lombok.Data;

/**
 * 请求入参或查询条件封装。
 */

@Data
public class DoctorParam {
    /** 医生ID（更新时必填）。 */
    private Long id;
    /** 医生工号。 */
    private String doctorNo;
    /** 医生姓名。 */
    private String name;
    /** 性别：1-男，2-女。 */
    private Integer gender;
    /** 职称。 */
    private String title;
    /** 科室。 */
    private String department;
    /** 手机号。 */
    private String phone;
    /** 邮箱。 */
    private String email;
    /** 擅长方向。 */
    private String specialty;
    /** 状态：1-启用，0-停用。 */
    private Integer status;
}
