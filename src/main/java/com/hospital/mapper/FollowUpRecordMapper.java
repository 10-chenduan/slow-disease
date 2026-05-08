package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.domain.entity.FollowUpRecord;
import com.hospital.domain.vo.report.FollowUpMonthlyCountRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 数据访问：FollowUpRecordMapper（MyBatis-Plus Mapper，复杂 SQL 见同名 XML）。
 */

@Mapper
public interface FollowUpRecordMapper extends BaseMapper<FollowUpRecord> {

    /**
     * 查询某份患者档案下的随访记录，并补齐患者/病种/医生信息。
     */
    List<FollowUpRecord> selectListWithRelationsByPatientRecordId(@Param("patientRecordId") Long patientRecordId);

    /**
     * 按记录主键查询，并一次性返回关联对象，减少 Controller 层二次查询。
     */
    FollowUpRecord selectByIdWithRelations(@Param("id") Long id);

    /**
     * 条件分页查询（按档案、医生、日期范围），用于管理端筛选。
     */
    Page<FollowUpRecord> selectPageWithRelations(
            Page<FollowUpRecord> page,
            @Param("patientRecordId") Long patientRecordId,
            @Param("doctorId") Long doctorId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    /** 按自然月统计随访次数（用于趋势图）。 */
    List<FollowUpMonthlyCountRow> countByFollowUpMonth(
            @Param("doctorId") Long doctorId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("diseaseTypeId") Long diseaseTypeId);

    default FollowUpRecord save(FollowUpRecord entity) {
        if (entity.getId() == null) {
            insert(entity);
        } else {
            updateById(entity);
        }
        return entity;
    }

    default Optional<FollowUpRecord> findById(Long id) {
        return Optional.ofNullable(selectById(id));
    }

    default List<FollowUpRecord> findByPatientRecordId(Long patientRecordId) {
        return selectListWithRelationsByPatientRecordId(patientRecordId);
    }

    default Optional<FollowUpRecord> findByIdWithRelations(Long id) {
        return Optional.ofNullable(selectByIdWithRelations(id));
    }

    default List<FollowUpRecord> findByDoctorId(Long doctorId) {
        return selectList(com.baomidou.mybatisplus.core.toolkit.Wrappers.<FollowUpRecord>lambdaQuery()
                .eq(FollowUpRecord::getDoctorId, doctorId));
    }

    default List<FollowUpRecord> findByFollowUpDate(LocalDate followUpDate) {
        return selectList(com.baomidou.mybatisplus.core.toolkit.Wrappers.<FollowUpRecord>lambdaQuery()
                .eq(FollowUpRecord::getFollowUpDate, followUpDate));
    }

    default List<FollowUpRecord> findByFollowUpDateBetween(LocalDate startDate, LocalDate endDate) {
        return selectList(com.baomidou.mybatisplus.core.toolkit.Wrappers.<FollowUpRecord>lambdaQuery()
                .between(FollowUpRecord::getFollowUpDate, startDate, endDate));
    }

    default Page<FollowUpRecord> findByConditions(Long patientRecordId, Long doctorId, LocalDate startDate,
                                                  LocalDate endDate, Page<FollowUpRecord> page) {
        return selectPageWithRelations(page, patientRecordId, doctorId, startDate, endDate);
    }

    default List<FollowUpRecord> findAll() {
        return selectList(null);
    }
}
