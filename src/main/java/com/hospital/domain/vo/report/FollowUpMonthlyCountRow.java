package com.hospital.domain.vo.report;

import lombok.Data;

/**
 * 按月统计随访记录条数（Mapper 查询结果行）。
 */
@Data
public class FollowUpMonthlyCountRow {
    private String yearMonth;
    private Long cnt;
}
