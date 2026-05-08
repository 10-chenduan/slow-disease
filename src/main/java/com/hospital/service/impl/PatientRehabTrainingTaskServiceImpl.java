package com.hospital.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.domain.dto.RehabTrainingTaskDTO;
import com.hospital.domain.vo.RehabTrainingUploadVO;
import com.hospital.domain.entity.FollowUpTask;
import com.hospital.domain.entity.PatientRecord;
import com.hospital.mapper.FollowUpTaskMapper;
import com.hospital.mapper.PatientRecordMapper;
import com.hospital.service.PatientRehabTrainingTaskService;
import com.hospital.util.RehabTrainingEvaluationHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * 服务实现：PatientRehabTrainingTaskServiceImpl，封装领域逻辑与编排。
 */

@Slf4j
@Service
public class PatientRehabTrainingTaskServiceImpl implements PatientRehabTrainingTaskService {

    private final FollowUpTaskMapper followUpTaskRepository;
    private final PatientRecordMapper patientRecordRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public PatientRehabTrainingTaskServiceImpl(FollowUpTaskMapper followUpTaskRepository,
                                               PatientRecordMapper patientRecordRepository) {
        this.followUpTaskRepository = followUpTaskRepository;
        this.patientRecordRepository = patientRecordRepository;
    }

    @Override
    public List<RehabTrainingTaskDTO> findOpenTasks(Long patientId) {
        LocalDateTime now = LocalDateTime.now();
        List<PatientRecord> records = patientRecordRepository.findByPatientId(patientId);
        return records.stream()
                .flatMap(r -> followUpTaskRepository.findByPatientRecordIdOrderByTaskDateDesc(r.getId()).stream())
                .filter(t -> t.getTaskType() != null && t.getTaskType() == 3)
                .filter(t -> t.getApplyStatus() != null && (t.getApplyStatus() == 1 || t.getApplyStatus() == 2))
                .filter(t -> t.getTaskStatus() == null || t.getTaskStatus() != 4)
                .filter(t -> RehabTrainingEvaluationHelper.extractPhotoUrl(t.getPatientEvaluation()) == null)
                .filter(t -> !RehabTrainingEvaluationHelper.isUploadLocked(t, now))
                .map(this::toDTO)
                .toList();
    }

    @Override
    public List<RehabTrainingTaskDTO> findRecentTasks(Long patientId, Integer limit) {
        int safeLimit = (limit == null || limit <= 0) ? 50 : Math.min(limit, 200);
        LocalDateTime now = LocalDateTime.now();
        List<PatientRecord> records = patientRecordRepository.findByPatientId(patientId);
        return records.stream()
                .flatMap(r -> followUpTaskRepository.findByPatientRecordIdOrderByTaskDateDesc(r.getId()).stream())
                .filter(t -> t.getTaskType() != null && t.getTaskType() == 3)
                .sorted((a, b) -> {
                    if (a.getTaskDate() == null && b.getTaskDate() == null) return 0;
                    if (a.getTaskDate() == null) return 1;
                    if (b.getTaskDate() == null) return -1;
                    return b.getTaskDate().compareTo(a.getTaskDate());
                })
                .limit(safeLimit)
                .map(t -> toDTO(t, now))
                .toList();
    }

    @Override
    public RehabTrainingUploadVO uploadPhoto(Long taskId, Long patientId, MultipartFile photo) {
        if (photo == null || photo.isEmpty()) {
            throw new RuntimeException("未选择训练照片文件");
        }
        String contentType = photo.getContentType();
        if (contentType == null || (!contentType.startsWith("image/"))) {
            throw new RuntimeException("仅支持图片文件上传");
        }

        FollowUpTask task = followUpTaskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("训练任务不存在"));

        LocalDateTime now = LocalDateTime.now();
        if (RehabTrainingEvaluationHelper.isUploadLocked(task, now)) {
            throw new RuntimeException("已超过结果上传时限，系统已记为预期未完成，无法补传");
        }

        boolean belongsToPatient = patientRecordRepository.findByIdWithRelations(task.getPatientRecordId())
                .map(pr -> pr.getPatientId() != null && pr.getPatientId().equals(patientId))
                .orElse(false);
        if (!belongsToPatient) {
            throw new RuntimeException("无权上传该任务照片");
        }
        if (task.getTaskType() == null || task.getTaskType() != 3) {
            throw new RuntimeException("该任务不是康复训练任务");
        }
        if (task.getTaskStatus() != null && task.getTaskStatus() == 4) {
            throw new RuntimeException("该训练任务已取消，无法上传照片");
        }
        if (task.getApplyStatus() != null && task.getApplyStatus() == 3) {
            throw new RuntimeException("该任务审核未通过，无需上传训练照片");
        }
        if (RehabTrainingEvaluationHelper.extractPhotoUrl(task.getPatientEvaluation()) != null) {
            throw new RuntimeException("该任务已上传训练照片，无需重复上传");
        }

        try {
            String ext = guessExtension(photo.getOriginalFilename(), contentType);
            String dirPath = "./uploads/images/rehab-training/" + patientId;
            Files.createDirectories(Path.of(dirPath));

            String filename = "task_" + taskId + "_" +
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ext;
            Path target = Path.of(dirPath, filename);
            Files.copy(photo.getInputStream(), target);

            String photoUrl = "/images/rehab-training/" + patientId + "/" + filename;
            Map<String, Object> json = RehabTrainingEvaluationHelper.parseToMap(task.getPatientEvaluation());
            json.put("photoUrl", photoUrl);
            json.put("uploadTime", LocalDateTime.now().toString());

            try {
                task.setPatientEvaluation(objectMapper.writeValueAsString(json));
            } catch (Exception e) {
                task.setPatientEvaluation(photoUrl);
            }
            task.setPatientConfirmStatus(2);
            task.setApplyStatus(2);
            task.setPatientConfirmTime(LocalDateTime.now());
            if (task.getTaskStatus() != null && task.getTaskStatus() == 1) {
                task.setTaskStatus(2);
            }
            followUpTaskRepository.save(task);
            return new RehabTrainingUploadVO(photoUrl);
        } catch (IOException e) {
            log.error("上传训练照片失败", e);
            throw new RuntimeException("上传失败，请稍后重试");
        }
    }

    private RehabTrainingTaskDTO toDTO(FollowUpTask t) {
        return toDTO(t, LocalDateTime.now());
    }

    private RehabTrainingTaskDTO toDTO(FollowUpTask t, LocalDateTime now) {
        Map<String, Object> map = RehabTrainingEvaluationHelper.parseToMap(t.getPatientEvaluation());
        String photoUrl = (String) map.get("photoUrl");
        if (photoUrl != null && photoUrl.trim().isEmpty()) {
            photoUrl = null;
        }
        LocalDateTime submitTime = null;
        Object uploadTime = map.get("uploadTime");
        if (uploadTime instanceof String s) {
            try {
                submitTime = LocalDateTime.parse(s);
            } catch (Exception ignored) {
            }
        }
        String planName = t.getFollowUpPlan() == null ? null : t.getFollowUpPlan().getPlanName();
        String doctorName = t.getDoctor() == null ? null : t.getDoctor().getName();

        LocalDateTime deadline = RehabTrainingEvaluationHelper.computeUploadDeadline(t);
        boolean locked = RehabTrainingEvaluationHelper.isUploadLocked(t, now);

        return new RehabTrainingTaskDTO(
                t.getId(), t.getPatientRecordId(), t.getFollowUpPlanId(), planName, t.getDescription(),
                t.getTaskDate(), t.getTaskStatus(), t.getDoctorId(), doctorName, photoUrl, submitTime,
                deadline,
                locked
        );
    }

    private String guessExtension(String originalFilename, String contentType) {
        if (originalFilename != null && originalFilename.contains(".")) {
            return originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        if (contentType != null) {
            if (contentType.contains("png")) return ".png";
            if (contentType.contains("jpeg") || contentType.contains("jpg")) return ".jpg";
            if (contentType.contains("webp")) return ".webp";
            if (contentType.contains("gif")) return ".gif";
        }
        return ".jpg";
    }
}
