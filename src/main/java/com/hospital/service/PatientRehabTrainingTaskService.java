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
}
