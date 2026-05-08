package com.hospital.domain.dto;

import lombok.Data;
import java.time.LocalDate;

/**
 * 患者数据传输对象
 */
@Data
public class PatientDTO {
    /** 主键ID。 */
    private Long id;
    /** 患者编号。 */
    private String patientNo;
    /** 姓名。 */
    private String name;
    /** 性别：1-男，2-女。 */
    private Integer gender;
    /** 出生日期。 */
    private LocalDate birthDate;
    /** 年龄。 */
    private Integer age;
    /** 身份证号。 */
    private String idCard;
    /** 手机号。 */
    private String phone;
    /** 紧急联系人。 */
    private String emergencyContact;
    /** 紧急联系人电话。 */
    private String emergencyPhone;
    /** 地址。 */
    private String address;
    /** 职业。 */
    private String occupation;
    /** 医保类型。 */
    private String insuranceType;
    /** 医保编号。 */
    private String insuranceNo;
    /** 备注。 */
    private String remark;
    /** 状态：1-启用，0-停用。 */
    private Integer status;
}

