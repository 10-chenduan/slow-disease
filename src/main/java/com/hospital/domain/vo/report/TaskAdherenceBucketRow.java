package com.hospital.domain.vo.report;

import lombok.Data;

/** 随访任务维度：近窗内按患者聚合完成率后再分桶（ Mapper 单行结果）。 */
@Data
public class TaskAdherenceBucketRow {
    private Long highCount;
    private Long mediumCount;
    private Long lowCount;
}
