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
 * 持久化实体，与表 SysUser 对应（字段见 Mapper / 表结构）。
 */

@Data
@TableName("sys_user")
@JsonIgnoreProperties({"handler"})
public class SysUser {

    @TableId(type = IdType.AUTO)
    /** 主键ID。 */
    private Long id;

    /** 用户名。 */
    private String username;

    /** 密码（加密后存储）。 */
    private String password;

    /** 真实姓名。 */
    private String realName;

    /** 用户类型：1-管理员，2-医生，3-患者。 */
    private Integer userType;

    /** 关联医生ID（userType=2 时使用）。 */
    private Long doctorId;

    /** 关联患者ID（userType=3 时使用）。 */
    private Long patientId;

    /** 手机号。 */
    private String phone;

    /** 邮箱。 */
    private String email;

    /** 状态：1-正常，0-禁用。 */
    private Integer status = 1;

    /** 最后登录时间。 */
    private LocalDateTime lastLoginTime;

    @TableField(fill = FieldFill.INSERT)
    /** 创建时间。 */
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    /** 更新时间。 */
    private LocalDateTime updateTime;
}
