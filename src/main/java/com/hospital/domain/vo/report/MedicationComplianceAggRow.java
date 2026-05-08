package com.hospital.domain.vo.report;

import lombok.Data;

/** 用药提醒依从性汇总（Mapper 单行）。 */
@Data
public class MedicationComplianceAggRow {
    private Long takenClosed;
    private Long pendingNoFeedback;
    private Long reportedNotTaken;
    private Long otherClosed;
}
