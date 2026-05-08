package com.hospital.domain.vo.report;

import lombok.Data;

/** 按月任务完成率（百分比 + 分子分母）。 */
@Data
public class MonthlyRatePointVO {
    private String month;
    private String label;
    /** 0–100，分母为 0 时为 0。 */
    private double ratePercent;
    private long completed;
    private long total;
}
