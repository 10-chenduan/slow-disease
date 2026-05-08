package com.hospital.domain.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 患者回传服药结果
 */
@Data
public class MedicationReminderSubmitDTO {
    /** 服药结果：1=已服药，0=未服药。 */
    private Integer takenResult;

    /** 可选：患者实际服药时间。 */
    private LocalDateTime takenTime;
}

