package com.hospital.domain.vo.report;

import lombok.Data;

/** 高风险评估按月去重患者数（Mapper 行）。 */
@Data
public class HighRiskMonthRow {
    private String yearMonth;
    private Long distinctPatients;
}
