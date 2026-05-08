package com.hospital.domain.vo.report;

import lombok.Data;

/**
 * 病种饼图单项（与 ECharts 数据结构对齐）。
 */
@Data
public class DiseasePieItemVO {
    private String name;
    private long value;
    private String category;
}
