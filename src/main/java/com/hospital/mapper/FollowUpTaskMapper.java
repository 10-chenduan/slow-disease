package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hospital.domain.entity.FollowUpTask;
import com.hospital.domain.vo.report.TaskAdherenceBucketRow;
import com.hospital.domain.vo.report.TaskMonthAggRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 数据访问：FollowUpTaskMapper（MyBatis-Plus Mapper，复杂 SQL 见同名 XML）。
 */

@Mapper
public interface FollowUpTaskMapper extends BaseMapper<FollowUpTask> {

    /**
     * 查询患者侧待确认任务（通常用于患者确认“是否接受本次随访安排”）。
     */
    List<FollowUpTask> selectPendingConfirmByPatientId(@Param("patientId") Long patientId);

    /**
     * 查询到期待执行任务（用于医生侧待办与定时调度）。
     */
    List<FollowUpTask> selectTasksNeedExecute(@Param("today") LocalDate today);

    /**
     * 查询等待患者确认的任务（task_type=3），按任务日期升序返回。
     */
    List<FollowUpTask> selectPendingPatientConfirmTasks(@Param("applyStatus") Integer applyStatus);

    /** 康复任务（task_type=3）按月：完成数、有效任务总数（不含已取消）。 */
    List<TaskMonthAggRow> aggregateRehabCompletionByMonth(
            @Param("doctorId") Long doctorId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("diseaseTypeId") Long diseaseTypeId);

    /** 常规随访任务（task_type≠3）按月完成率口径同上。 */
    List<TaskMonthAggRow> aggregateRoutineCompletionByMonth(
            @Param("doctorId") Long doctorId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("diseaseTypeId") Long diseaseTypeId);

    /**
     * 近 30 天窗口（由 Service 传入起止日期）内，按档案聚合任务完成率后统计高（≥80%）/中/低人数。
     */
    TaskAdherenceBucketRow aggregatePatientTaskAdherenceBuckets(
            @Param("doctorId") Long doctorId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("diseaseTypeId") Long diseaseTypeId);

    default FollowUpTask save(FollowUpTask entity) {
        if (entity.getId() == null) {
            insert(entity);
        } else {
            updateById(entity);
        }
        return entity;
    }

    default Optional<FollowUpTask> findById(Long id) {
        return Optional.ofNullable(selectById(id));
    }

    default List<FollowUpTask> findPendingConfirmByPatientId(Long patientId) {
        return selectPendingConfirmByPatientId(patientId);
    }

    default List<FollowUpTask> findTasksNeedExecute(LocalDate today) {
        return selectTasksNeedExecute(today);
    }

    default List<FollowUpTask> findByPatientRecordIdOrderByTaskDateDesc(Long patientRecordId) {
        return selectList(Wrappers.<FollowUpTask>lambdaQuery()
                .eq(FollowUpTask::getPatientRecordId, patientRecordId)
                .orderByDesc(FollowUpTask::getTaskDate));
    }

    default List<FollowUpTask> findByDoctorIdOrderByTaskDateDesc(Long doctorId) {
        return selectList(Wrappers.<FollowUpTask>lambdaQuery()
                .eq(FollowUpTask::getDoctorId, doctorId)
                .orderByDesc(FollowUpTask::getTaskDate));
    }

    default List<FollowUpTask> findByTaskStatusOrderByTaskDateAsc(Integer taskStatus) {
        return selectList(Wrappers.<FollowUpTask>lambdaQuery()
                .eq(FollowUpTask::getTaskStatus, taskStatus)
                .orderByAsc(FollowUpTask::getTaskDate));
    }

    default List<FollowUpTask> findPendingPatientConfirmTasks(Integer applyStatus) {
        return selectPendingPatientConfirmTasks(applyStatus);
    }

    default List<FollowUpTask> findByFollowUpPlanIdAndTaskStatusIn(Long followUpPlanId, List<Integer> taskStatuses) {
        return selectList(Wrappers.<FollowUpTask>lambdaQuery()
                .eq(FollowUpTask::getFollowUpPlanId, followUpPlanId)
                .in(FollowUpTask::getTaskStatus, taskStatuses));
    }

    default List<FollowUpTask> findAll() {
        return selectList(null);
    }
}
