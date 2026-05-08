package com.hospital.domain.vo.report;

import lombok.Data;

/** 随访任务按月聚合（Mapper 行）。 */
@Data
public class TaskMonthAggRow {
    private String yearMonth;
    private Long completed;
    private Long total;
}
