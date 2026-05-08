package com.hospital.domain.vo.report;

import lombok.Data;

/**
 * 按病种统计患者档案条数（Mapper 查询结果行）。
 */
@Data
public class DiseaseRecordCountRow {
    private String diseaseName;
    private String category;
    private Long recordCount;
}
