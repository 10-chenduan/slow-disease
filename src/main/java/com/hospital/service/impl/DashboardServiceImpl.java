package com.hospital.service.impl;

import com.hospital.domain.entity.FollowUpTask;
import com.hospital.domain.entity.HealthRiskAssessment;
import com.hospital.domain.entity.PatientRecord;
import com.hospital.domain.vo.DashboardStatisticsVO;
import com.hospital.mapper.FollowUpRecordMapper;
import com.hospital.mapper.FollowUpTaskMapper;
import com.hospital.mapper.HealthRiskAssessmentMapper;
import com.hospital.mapper.MedicationReminderInstanceMapper;
import com.hospital.mapper.MedicationReminderRuleMapper;
import com.hospital.mapper.PatientRecordMapper;
import com.hospital.mapper.PatientMapper;
import com.hospital.service.DashboardService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 仪表盘统计：支持管理员全院与单个责任医生的数据范围。
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    private final PatientMapper patientMapper;
    private final PatientRecordMapper patientRecordMapper;
    private final FollowUpRecordMapper followUpRecordMapper;
    private final HealthRiskAssessmentMapper healthRiskAssessmentMapper;
    private final FollowUpTaskMapper followUpTaskMapper;
    private final MedicationReminderRuleMapper medicationReminderRuleMapper;
    private final MedicationReminderInstanceMapper medicationReminderInstanceMapper;

    public DashboardServiceImpl(PatientMapper patientMapper,
                                PatientRecordMapper patientRecordMapper,
                                FollowUpRecordMapper followUpRecordMapper,
                                HealthRiskAssessmentMapper healthRiskAssessmentMapper,
                                FollowUpTaskMapper followUpTaskMapper,
                                MedicationReminderRuleMapper medicationReminderRuleMapper,
                                MedicationReminderInstanceMapper medicationReminderInstanceMapper) {
        this.patientMapper = patientMapper;
        this.patientRecordMapper = patientRecordMapper;
        this.followUpRecordMapper = followUpRecordMapper;
        this.healthRiskAssessmentMapper = healthRiskAssessmentMapper;
        this.followUpTaskMapper = followUpTaskMapper;
        this.medicationReminderRuleMapper = medicationReminderRuleMapper;
        this.medicationReminderInstanceMapper = medicationReminderInstanceMapper;
    }

    @Override
    public DashboardStatisticsVO getStatistics(Long scopedDoctorBizId) {
        return scopedDoctorBizId == null ? statisticsAll() : statisticsForDoctor(scopedDoctorBizId);
    }

    private DashboardStatisticsVO statisticsAll() {
        DashboardStatisticsVO vo = new DashboardStatisticsVO();
        LocalDate today = LocalDate.now();
        LocalDate thirtyDaysAgo = today.minusDays(30);
        LocalDate firstDayOfMonth = today.withDayOfMonth(1);

        vo.setTotalPatients(patientMapper.findAll().stream().filter(p -> p.getStatus() == 1).count());
        vo.setActiveRecords((long) patientRecordMapper.findByRecordStatus(1).size());
        LocalDate followUpHorizon = today.plusDays(30);
        vo.setNeedFollowUp((long) patientRecordMapper.findNeedFollowUp(followUpHorizon).size());
        vo.setHighRiskPatients((long) healthRiskAssessmentMapper.findHighRiskPatients(thirtyDaysAgo).size());
        vo.setActiveMedicationRules(medicationReminderRuleMapper.countByStatus(1));
        // 待回传/需关注：待回复(1) + 预期未完成(3)
        vo.setPendingMedicationReminders(medicationReminderInstanceMapper.countPendingOrOverdueAll());
        vo.setMonthFollowUps(followUpRecordMapper.findAll().stream()
                .filter(r -> r.getFollowUpDate() != null && !r.getFollowUpDate().isBefore(firstDayOfMonth))
                .count());
        vo.setPendingTasks((long) followUpTaskMapper.findTasksNeedExecute(today).size());
        return vo;
    }

    private DashboardStatisticsVO statisticsForDoctor(Long doctorBizId) {
        DashboardStatisticsVO vo = new DashboardStatisticsVO();
        LocalDate today = LocalDate.now();
        LocalDate thirtyDaysAgo = today.minusDays(30);
        LocalDate firstDayOfMonth = today.withDayOfMonth(1);

        List<PatientRecord> myRecords = patientRecordMapper.findByDoctorId(doctorBizId);
        Set<Long> myPatientIds = new HashSet<>();
        Set<Long> myRecordIds = new HashSet<>();
        for (PatientRecord r : myRecords) {
            if (r.getPatientId() != null) {
                myPatientIds.add(r.getPatientId());
            }
            if (r.getId() != null) {
                myRecordIds.add(r.getId());
            }
        }

        long activePatients = myPatientIds.stream()
                .map(pid -> patientMapper.findById(pid).orElse(null))
                .filter(Objects::nonNull)
                .filter(p -> p.getStatus() != null && p.getStatus() == 1)
                .count();
        vo.setTotalPatients(activePatients);

        vo.setActiveRecords(myRecords.stream()
                .filter(r -> r.getRecordStatus() != null && r.getRecordStatus() == 1)
                .count());

        LocalDate followUpHorizon = today.plusDays(30);
        vo.setNeedFollowUp(patientRecordMapper.findNeedFollowUp(followUpHorizon).stream()
                .filter(pr -> doctorBizId.equals(pr.getDoctorId()))
                .count());

        List<HealthRiskAssessment> highs = healthRiskAssessmentMapper.findHighRiskPatients(thirtyDaysAgo);
        vo.setHighRiskPatients(highs.stream()
                .filter(a -> a.getPatientId() != null && myPatientIds.contains(a.getPatientId()))
                .count());

        vo.setActiveMedicationRules(medicationReminderRuleMapper.findByStatus(1).stream()
                .filter(rule -> doctorBizId.equals(rule.getDoctorId()))
                .count());

        // 待回传/需关注：以“规则归属医生”为口径（待回复=1、预期未完成=3），与回传列表可对账
        vo.setPendingMedicationReminders(medicationReminderInstanceMapper.countPendingOrOverdueByRuleDoctorId(doctorBizId));

        vo.setMonthFollowUps(followUpRecordMapper.findAll().stream()
                .filter(fr -> fr.getFollowUpDate() != null && !fr.getFollowUpDate().isBefore(firstDayOfMonth))
                .filter(fr -> fr.getPatientRecordId() != null && myRecordIds.contains(fr.getPatientRecordId()))
                .count());

        List<FollowUpTask> pend = followUpTaskMapper.findTasksNeedExecute(today);
        vo.setPendingTasks((long) pend.stream()
                .filter(t -> doctorBizId.equals(t.getDoctorId()))
                .count());
        return vo;
    }
}
