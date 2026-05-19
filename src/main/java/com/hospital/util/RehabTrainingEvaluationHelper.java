package com.hospital.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.domain.entity.FollowUpTask;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 康复训练任务患者评价字段解析与上传时限计算（与 {@code PatientRehabTrainingTaskServiceImpl} 口径一致）。
 */
public final class RehabTrainingEvaluationHelper {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final LocalTime REHAB_UPLOAD_START_TIME = LocalTime.of(8, 0);
    private static final LocalTime REHAB_UPLOAD_END_TIME = LocalTime.of(20, 0);

    private RehabTrainingEvaluationHelper() {
    }

    /**
     * 从 patient_evaluation 中解析训练照片路径（相对站点根路径或完整 URL）。
     */
    public static String extractPhotoUrl(String patientEvaluation) {
        if (patientEvaluation == null || patientEvaluation.trim().isEmpty()) {
            return null;
        }
        Map<String, Object> map = parseToMap(patientEvaluation);
        Object url = map.get("photoUrl");
        if (url instanceof String s && !s.trim().isEmpty()) {
            return s;
        }
        String pe = patientEvaluation.trim();
        if (!pe.startsWith("{") && pe.startsWith("http")) {
            return pe;
        }
        return null;
    }

    /**
     * 康复训练照片上传开始时间：任务日当日 08:00。
     */
    public static LocalDateTime computeRehabPhotoUploadStartForDate(LocalDate taskDate) {
        if (taskDate == null) {
            return null;
        }
        return LocalDateTime.of(taskDate, REHAB_UPLOAD_START_TIME);
    }

    /**
     * 康复训练照片上传截止：任务日当日 20:00。
     */
    public static LocalDateTime computeRehabPhotoDeadlineForDate(LocalDate taskDate) {
        if (taskDate == null) {
            return null;
        }
        return LocalDateTime.of(taskDate, REHAB_UPLOAD_END_TIME);
    }

    /**
     * 结果上传截止时间：有任务日则按 {@link #computeRehabPhotoDeadlineForDate}；否则为创建时间 +12 小时。
     */
    public static LocalDateTime computeUploadDeadline(FollowUpTask task) {
        if (task == null) {
            return null;
        }
        if (task.getTaskDate() != null) {
            return computeRehabPhotoDeadlineForDate(task.getTaskDate());
        }
        if (task.getCreateTime() != null) {
            return task.getCreateTime().plusHours(12);
        }
        return null;
    }

    /**
     * 是否在康复训练照片可上传时间窗（任务日 08:00-20:00，含边界）内。
     */
    public static boolean isWithinUploadWindow(FollowUpTask task, LocalDateTime now) {
        if (task == null || task.getTaskDate() == null || now == null) {
            return false;
        }
        LocalDateTime start = computeRehabPhotoUploadStartForDate(task.getTaskDate());
        LocalDateTime deadline = computeRehabPhotoDeadlineForDate(task.getTaskDate());
        if (start == null || deadline == null) {
            return false;
        }
        return !now.isBefore(start) && !now.isAfter(deadline);
    }

    /**
     * 未上传照片且已超过截止时间（仅按时间窗判定是否锁定）。
     */
    public static boolean isUploadLocked(FollowUpTask task, LocalDateTime now) {
        if (task == null || task.getTaskType() == null || task.getTaskType() != 3) {
            return false;
        }
        if (extractPhotoUrl(task.getPatientEvaluation()) != null) {
            return false;
        }
        if (task.getTaskStatus() != null && task.getTaskStatus() == 4) {
            return true;
        }
        LocalDateTime deadline = computeUploadDeadline(task);
        return deadline != null && now.isAfter(deadline);
    }

    public static Map<String, Object> parseToMap(String patientEvaluation) {
        if (patientEvaluation == null || patientEvaluation.trim().isEmpty()) {
            return new HashMap<>();
        }
        String s = patientEvaluation.trim();
        if (!s.startsWith("{")) {
            Map<String, Object> m = new HashMap<>();
            m.put("photoUrl", s);
            return m;
        }
        try {
            return MAPPER.readValue(s, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            Map<String, Object> m = new HashMap<>();
            m.put("photoUrl", s);
            return m;
        }
    }
}
