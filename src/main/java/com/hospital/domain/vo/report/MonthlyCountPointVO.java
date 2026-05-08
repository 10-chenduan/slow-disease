package com.hospital.domain.vo.report;

import lombok.Data;

/** 按月人数/次数统计。 */
@Data
public class MonthlyCountPointVO {
    private String month;
    private String label;
    private long count;
}
