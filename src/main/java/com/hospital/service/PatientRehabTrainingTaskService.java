package com.hospital.service;

import com.hospital.domain.vo.RehabTrainingUploadVO;
import com.hospital.domain.dto.RehabTrainingTaskDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 业务服务：PatientRehabTrainingTaskService，供 Controller 调用。
 */

public interface PatientRehabTrainingTaskService {
    List<RehabTrainingTaskDTO> findOpenTasks(Long patientId);
    List<RehabTrainingTaskDTO> findRecentTasks(Long patientId, Integer limit);
    RehabTrainingUploadVO uploadPhoto(Long taskId, Long patientId, MultipartFile photo);

    /** 任务日 08:00–20:00 内撤销已上传的训练照片，便于患者更换照片。 */
    void revokePhoto(Long taskId, Long patientId);
}
