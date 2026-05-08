package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hospital.domain.entity.MedicationReminderInstance;
import com.hospital.domain.vo.report.MedicationComplianceAggRow;
import com.hospital.domain.vo.report.TaskMonthAggRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 数据访问：MedicationReminderInstanceMapper（MyBatis-Plus Mapper，复杂 SQL 见同名 XML）。
 */

@Mapper
public interface MedicationReminderInstanceMapper extends BaseMapper<MedicationReminderInstance> {

    /**
     * 统计某个提醒状态的实例数量（用于看板/监控）。
     */
    @Select("SELECT COUNT(*) FROM medication_reminder_instance WHERE remind_status = #{status}")
    long countByRemindStatus(@Param("status") Integer status);

    /**
     * 统计“待回传/需关注”的提醒实例数量（含：待回复=1、预期未完成=3）。
     *
     * <p>工作台口径：提醒进入 3（预期未完成）后虽不可再回传，但仍需要医护关注与干预，因此一并计入。</p>
     */
    @Select("SELECT COUNT(*) FROM medication_reminder_instance WHERE remind_status IN (1,3)")
    long countPendingOrOverdueAll();

    /**
     * 统计某个医生名下（按规则归属 doctor_id）的待回传实例数量。
     *
     * <p>用于医生端工作台“待患者回传的提醒”卡片，确保可与回传列表对账。</p>
     */
    long countPendingOrOverdueByRuleDoctorId(@Param("doctorId") Long doctorId);

    /**
     * 查询某个医生名下最近的回传记录（按 sent_time 倒序），可选按患者过滤。
     */
    List<MedicationReminderInstance> selectRecentInstancesForDoctor(@Param("doctorId") Long doctorId,
                                                                    @Param("patientId") Long patientId,
                                                                    @Param("limit") Integer limit);

    /**
     * 查询在给定时间点前已发送且仍未闭环的提醒实例（用于催办或补发）。
     */
    List<MedicationReminderInstance> selectOpenInstancesWithSentTimeBefore(
            @Param("remindStatus") Integer remindStatus,
            @Param("sentTime") LocalDateTime sentTime);

    List<MedicationReminderInstance> selectTop200ByPatientIdOrderBySentTimeDesc(@Param("patientId") Long patientId);

    List<MedicationReminderInstance> selectByPatientIdOrderBySentTimeDesc(@Param("patientId") Long patientId);

    List<MedicationReminderInstance> selectTop200ByOrderBySentTimeDesc();

    List<MedicationReminderInstance> selectTop3000ByOrderBySentTimeDesc();

    List<MedicationReminderInstance> selectByCycleIdAndPatientId(
            @Param("cycleId") String cycleId,
            @Param("patientId") Long patientId);

    /** 用药提醒依从性四分类（按发送时间、规则归属医生过滤）。 */
    MedicationComplianceAggRow aggregateComplianceBuckets(
            @Param("doctorId") Long doctorId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * 按月统计用药提醒「确认服药闭环」数与发送总数（用于确认率折线）。
     *
     * @param diseaseTypeId 按患者当前档案病种过滤（任一匹配档案即可）；null 表示不按病种过滤
     */
    List<TaskMonthAggRow> aggregateMedicationCompletionBySentMonth(
            @Param("doctorId") Long doctorId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("diseaseTypeId") Long diseaseTypeId);

    /**
     * 用于“幂等去重”：同一周期 + 同一重试序号 + 同一状态是否已存在。
     */
    default boolean existsByCycleIdAndAttemptIndexAndRemindStatus(
            String cycleId, Integer attemptIndex, Integer remindStatus) {
        return selectCount(Wrappers.<MedicationReminderInstance>lambdaQuery()
                .eq(MedicationReminderInstance::getCycleId, cycleId)
                .eq(MedicationReminderInstance::getAttemptIndex, attemptIndex)
                .eq(MedicationReminderInstance::getRemindStatus, remindStatus)) > 0;
    }

    default MedicationReminderInstance save(MedicationReminderInstance entity) {
        if (entity.getId() == null) {
            insert(entity);
        } else {
            updateById(entity);
        }
        return entity;
    }

    default void saveAll(Iterable<MedicationReminderInstance> entities) {
        for (MedicationReminderInstance e : entities) {
            save(e);
        }
    }

    default Optional<MedicationReminderInstance> findById(Long id) {
        return Optional.ofNullable(selectById(id));
    }

    default List<MedicationReminderInstance> findByPatientIdAndRemindStatus(Long patientId, Integer remindStatus) {
        return selectList(Wrappers.<MedicationReminderInstance>lambdaQuery()
                .eq(MedicationReminderInstance::getPatientId, patientId)
                .eq(MedicationReminderInstance::getRemindStatus, remindStatus));
    }

    default List<MedicationReminderInstance> findByRemindStatus(Integer remindStatus) {
        return selectList(Wrappers.<MedicationReminderInstance>lambdaQuery()
                .eq(MedicationReminderInstance::getRemindStatus, remindStatus));
    }

    default List<MedicationReminderInstance> findOpenInstancesWithSentTimeBefore(Integer remindStatus, LocalDateTime sentTime) {
        return selectOpenInstancesWithSentTimeBefore(remindStatus, sentTime);
    }

    default List<MedicationReminderInstance> findTop200ByPatientIdOrderBySentTimeDesc(Long patientId) {
        return selectTop200ByPatientIdOrderBySentTimeDesc(patientId);
    }

    default List<MedicationReminderInstance> findByPatientIdOrderBySentTimeDesc(Long patientId) {
        return selectByPatientIdOrderBySentTimeDesc(patientId);
    }

    default List<MedicationReminderInstance> findTop200ByOrderBySentTimeDesc() {
        return selectTop200ByOrderBySentTimeDesc();
    }

    default List<MedicationReminderInstance> findTop3000ByOrderBySentTimeDesc() {
        return selectTop3000ByOrderBySentTimeDesc();
    }

    default List<MedicationReminderInstance> findByCycleIdAndPatientId(String cycleId, Long patientId) {
        return selectByCycleIdAndPatientId(cycleId, patientId);
    }
}
