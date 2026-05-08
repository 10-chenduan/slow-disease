package com.hospital.domain.vo.report;

import lombok.Data;

/** 通用聚合行：整型键 + 计数（Mapper 结果）。 */
@Data
public class IntCountRow {
    private Integer key;
    private Long cnt;
}
