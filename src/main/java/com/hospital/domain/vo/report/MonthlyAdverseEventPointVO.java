package com.hospital.domain.vo.report;

import lombok.Data;

/**
 * 不良事件按月堆叠柱状图点数（暂无独立事件表时使用占位聚合，默认为 0）。
 */
@Data
public class MonthlyAdverseEventPointVO {
    private String month;
    private String label;
    /** 疼痛加重。 */
    private long painIncreased;
    /** 跌倒。 */
    private long fall;
    /** 非计划复诊或住院（口径可与业务回填表对接后替换）。 */
    private long unplannedVisit;
}
