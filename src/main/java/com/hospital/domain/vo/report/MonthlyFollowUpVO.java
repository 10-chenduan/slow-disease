package com.hospital.domain.vo.report;

import lombok.Data;

/**
 * 随访趋势单月数据（含补齐的零值月份）。
 */
@Data
public class MonthlyFollowUpVO {
    /** yyyy-MM */
    private String month;
    /** 展示用标签，如 2026年5月 */
    private String label;
    private long count;
}
