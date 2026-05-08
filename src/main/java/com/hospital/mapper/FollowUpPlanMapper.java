package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.domain.entity.FollowUpPlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 数据访问：FollowUpPlanMapper（MyBatis-Plus Mapper，复杂 SQL 见同名 XML）。
 */

@Mapper
public interface FollowUpPlanMapper extends BaseMapper<FollowUpPlan> {

    /**
     * 查询“需要自动生成随访任务”的计划。
     * 条件：计划启用 + 允许自动生成 + 下次随访日期不晚于传入日期。
     */
    @Select("SELECT * FROM follow_up_plan WHERE plan_status = 1 AND auto_generate_task = 1 AND next_follow_up_date <= #{date}")
    List<FollowUpPlan> selectPlansNeedGenerateTask(@Param("date") LocalDate date);

    /**
     * 带关联信息的分页查询（患者、病种、医生），用于管理端列表页。
     */
    Page<FollowUpPlan> selectPageWithRelations(
            Page<FollowUpPlan> page,
            @Param("patientRecordId") Long patientRecordId,
            @Param("doctorId") Long doctorId,
            @Param("planStatus") Integer planStatus,
            @Param("planType") Integer planType
    );

    default FollowUpPlan save(FollowUpPlan entity) {
        if (entity.getId() == null) {
            insert(entity);
        } else {
            updateById(entity);
        }
        return entity;
    }

    default Optional<FollowUpPlan> findById(Long id) {
        return Optional.ofNullable(selectById(id));
    }

    default List<FollowUpPlan> findAll() {
        return selectList(null);
    }

    default List<FollowUpPlan> findByPatientRecordId(Long patientRecordId) {
        return selectList(Wrappers.<FollowUpPlan>lambdaQuery().eq(FollowUpPlan::getPatientRecordId, patientRecordId));
    }

    default List<FollowUpPlan> findByDoctorId(Long doctorId) {
        return selectList(Wrappers.<FollowUpPlan>lambdaQuery().eq(FollowUpPlan::getDoctorId, doctorId));
    }

    default List<FollowUpPlan> findByPlanStatus(Integer planStatus) {
        return selectList(Wrappers.<FollowUpPlan>lambdaQuery().eq(FollowUpPlan::getPlanStatus, planStatus));
    }

    default List<FollowUpPlan> findPlansNeedGenerateTask(LocalDate date) {
        return selectPlansNeedGenerateTask(date);
    }

    default Page<FollowUpPlan> findByConditions(Long patientRecordId, Long doctorId, Integer planStatus, Integer planType,
                                               Page<FollowUpPlan> page) {
        return selectPageWithRelations(page, patientRecordId, doctorId, planStatus, planType);
    }
}
