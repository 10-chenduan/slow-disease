package com.hospital.domain.query;

import lombok.Data;

/**
 * 请求入参或查询条件封装。
 */

@Data
public class RehabTrainingPhotoUploadParam {
    /** 患者ID（用于校验上传者身份与任务归属）。 */
    private Long patientId;
}
