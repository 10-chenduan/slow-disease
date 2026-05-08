package com.hospital.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 视图/接口出参对象（VO）。
 */

@Data
@AllArgsConstructor
public class RehabTrainingUploadVO {
    /** 训练照片访问地址。 */
    private String photoUrl;
}
