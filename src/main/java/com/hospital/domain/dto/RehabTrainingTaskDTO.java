package com.hospital.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 患者端：康复训练任务展示DTO
 *
 * 说明：
 * - 复用 follow_up_task.taskType=3（上门随访，且待患者审核）作为康复训练任务类型
 * - 训练照片 URL 复用 follow_up_task.patientEvaluation（内部用 JSON 存储，避免改表结构）
 */
@Data
@AllArgsConstructor
public class RehabTrainingTaskDTO {
    /** 任务ID。 */
    private Long id;
    /** 患者档案ID。 */
    private Long patientRecordId;
    /** 随访计划ID。 */
    private Long followUpPlanId;

    /** 计划名称。 */
    private String planName;
    /** 任务描述。 */
    private String description;

    /** 任务日期。 */
    private LocalDate taskDate;
    /** 任务状态：1待执行，2执行中，3已完成，4已取消，5已逾期。 */
    private Integer taskStatus;

    /** 医生ID。 */
    private Long doctorId;
    /** 医生姓名。 */
    private String doctorName;

    /** 训练照片URL（为空表示尚未上传）。 */
    private String trainingPhotoUrl;
    /** 训练照片提交时间（为空表示尚未上传）。 */
    private LocalDateTime trainingPhotoSubmitTime;

    /** 上传截止时间（任务日当日 20:00 前须完成结果上传）。 */
    private LocalDateTime uploadDeadline;

    /** 已超过上传时限且未上传照片，不可再补传（预期未完成）。 */
    private Boolean uploadLocked;

    /** 任务日 08:00–20:00 内且已存档训练照片时，允许撤销后重新上传。 */
    private Boolean revokePhotoAllowed;
}

