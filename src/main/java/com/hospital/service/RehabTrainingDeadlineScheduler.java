package com.hospital.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hospital.domain.entity.FollowUpTask;
import com.hospital.mapper.FollowUpTaskMapper;
import com.hospital.util.RehabTrainingEvaluationHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 康复训练：超过上传时限仍未上传照片的任务自动标记为逾期（预期未完成），与患者端展示口径一致。
 */
@Slf4j
@Component
public class RehabTrainingDeadlineScheduler {

    private final FollowUpTaskMapper followUpTaskMapper;

    public RehabTrainingDeadlineScheduler(FollowUpTaskMapper followUpTaskMapper) {
        this.followUpTaskMapper = followUpTaskMapper;
    }

    @Scheduled(fixedDelay = 60_000)
    public void markOverdueRehabTasksWithoutPhoto() {
        try {
            LocalDateTime now = LocalDateTime.now();
            var candidates = followUpTaskMapper.selectList(
                    Wrappers.<FollowUpTask>lambdaQuery()
                            .eq(FollowUpTask::getTaskType, 3)
                            .in(FollowUpTask::getTaskStatus, 1, 2));
            for (FollowUpTask t : candidates) {
                if (RehabTrainingEvaluationHelper.extractPhotoUrl(t.getPatientEvaluation()) != null) {
                    continue;
                }
                LocalDateTime deadline = RehabTrainingEvaluationHelper.computeUploadDeadline(t);
                if (deadline == null || !now.isAfter(deadline)) {
                    continue;
                }
                t.setTaskStatus(5);
                followUpTaskMapper.updateById(t);
            }
        } catch (Exception e) {
            log.error("康复训练上传时限逾期标记失败", e);
        }
    }
}
