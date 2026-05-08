package com.hospital.domain.vo.report;

import lombok.Data;

/**
 * 按病种「管理分类」汇总的表格行。
 */
@Data
public class CategoryBreakdownItemVO {
    private String category;
    private String diseases;
    private long count;
    private String percent;
}
