package com.hospital.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.domain.entity.FollowUpTask;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 康复训练任务患者评价字段解析与上传时限计算（与 {@code PatientRehabTrainingTaskServiceImpl} 口径一致）。
 */
public final class RehabTrainingEvaluationHelper {

    private static final ObjectMapper MAPPER = new ObjectMapper();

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
     * 结果上传截止时间：任务日 0 点起 12 小时内须完成上传；无任务日时退回为创建时间 +12 小时。
     */
    public static LocalDateTime computeUploadDeadline(FollowUpTask task) {
        if (task == null) {
            return null;
        }
        if (task.getTaskDate() != null) {
            return LocalDateTime.of(task.getTaskDate(), LocalTime.MIDNIGHT).plusHours(12);
        }
        if (task.getCreateTime() != null) {
            return task.getCreateTime().plusHours(12);
        }
        return null;
    }

    /**
     * 未上传照片且已超过截止时间，或任务已被标记为逾期（未闭环）。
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
        if (task.getTaskStatus() != null && task.getTaskStatus() == 5) {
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
