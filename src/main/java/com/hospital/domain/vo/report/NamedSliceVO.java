package com.hospital.domain.vo.report;

import lombok.Data;

/** 命名切片（饼图/条形）。 */
@Data
public class NamedSliceVO {
    private String name;
    private long value;
}
