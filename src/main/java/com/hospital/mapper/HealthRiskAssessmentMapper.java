package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hospital.domain.entity.HealthRiskAssessment;
import com.hospital.domain.vo.report.HighRiskMonthRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 数据访问：HealthRiskAssessmentMapper（MyBatis-Plus Mapper，复杂 SQL 见同名 XML）。
 */

@Mapper
public interface HealthRiskAssessmentMapper extends BaseMapper<HealthRiskAssessment> {

    /**
     * 查询患者的最新评估结果（按评估日期倒序）。
     */
    List<HealthRiskAssessment> selectLatestByPatientId(@Param("patientId") Long patientId);

    /**
     * 查询一段时间内的高风险评估记录，用于高风险复评与看板统计。
     */
    List<HealthRiskAssessment> selectHighRiskPatients(@Param("startDate") LocalDate startDate);

    /** 中高风险（overall_risk_level≥2）评估按月去重患者数。 */
    List<HighRiskMonthRow> countHighRiskDistinctPatientsByMonth(
            @Param("doctorId") Long doctorId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("diseaseTypeId") Long diseaseTypeId);

    default HealthRiskAssessment save(HealthRiskAssessment entity) {
        if (entity.getId() == null) {
            insert(entity);
        } else {
            updateById(entity);
        }
        return entity;
    }

    default Optional<HealthRiskAssessment> findById(Long id) {
        return Optional.ofNullable(selectById(id));
    }

    default List<HealthRiskAssessment> findByPatientIdOrderByAssessmentDateDesc(Long patientId) {
        return selectList(Wrappers.<HealthRiskAssessment>lambdaQuery()
                .eq(HealthRiskAssessment::getPatientId, patientId)
                .orderByDesc(HealthRiskAssessment::getAssessmentDate));
    }

    default List<HealthRiskAssessment> findByPatientRecordIdOrderByAssessmentDateDesc(Long patientRecordId) {
        return selectList(Wrappers.<HealthRiskAssessment>lambdaQuery()
                .eq(HealthRiskAssessment::getPatientRecordId, patientRecordId)
                .orderByDesc(HealthRiskAssessment::getAssessmentDate));
    }

    default List<HealthRiskAssessment> findLatestByPatientId(Long patientId) {
        return selectLatestByPatientId(patientId);
    }

    default List<HealthRiskAssessment> findHighRiskPatients(LocalDate startDate) {
        return selectHighRiskPatients(startDate);
    }

    default List<HealthRiskAssessment> findAll() {
        return selectList(null);
    }
}
