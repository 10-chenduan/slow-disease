package com.hospital.domain.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 手动下发用药提醒实例：单项（对应一条规则的待处理实例）。
 */
@Data
public class MedicationReminderManualItemDTO {

    private Long ruleId;

    /** 计划提醒时间；可空，由服务按条目顺序自动错开。 */
    private LocalDateTime dueTime;
}
