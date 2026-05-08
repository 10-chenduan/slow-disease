package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.domain.entity.PatientRecord;
import com.hospital.domain.vo.report.DiseaseRecordCountRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 数据访问：PatientRecordMapper（MyBatis-Plus Mapper，复杂 SQL 见同名 XML）。
 */

@Mapper
public interface PatientRecordMapper extends BaseMapper<PatientRecord> {

    List<PatientRecord> selectListWithRelationsByPatientId(@Param("patientId") Long patientId);

    PatientRecord selectByIdWithRelations(@Param("id") Long id);

    List<PatientRecord> selectNeedFollowUp(@Param("endDate") LocalDate endDate);

    Page<PatientRecord> selectPageWithRelations(
            Page<PatientRecord> page,
            @Param("patientId") Long patientId,
            @Param("doctorId") Long doctorId,
            @Param("diseaseTypeId") Long diseaseTypeId,
            @Param("recordStatus") Integer recordStatus
    );

    /** 按病种汇总档案条数（用于统计图表）。 */
    List<DiseaseRecordCountRow> countRecordsGroupedByDisease(@Param("doctorId") Long doctorId);

    /** 责任范围内去重患者人数。 */
    Long countDistinctPatients(@Param("doctorId") Long doctorId);

    /** 未关联病种的档案条数。 */
    Long countRecordsMissingDisease(@Param("doctorId") Long doctorId);

    default PatientRecord save(PatientRecord entity) {
        if (entity.getId() == null) {
            insert(entity);
        } else {
            updateById(entity);
        }
        return entity;
    }

    default Optional<PatientRecord> findById(Long id) {
        return Optional.ofNullable(selectById(id));
    }

    default List<PatientRecord> findByPatientId(Long patientId) {
        return selectListWithRelationsByPatientId(patientId);
    }

    default Optional<PatientRecord> findByIdWithRelations(Long id) {
        return Optional.ofNullable(selectByIdWithRelations(id));
    }

    default List<PatientRecord> findByDoctorId(Long doctorId) {
        return selectList(Wrappers.<PatientRecord>lambdaQuery().eq(PatientRecord::getDoctorId, doctorId));
    }

    default List<PatientRecord> findByRecordStatus(Integer recordStatus) {
        return selectList(Wrappers.<PatientRecord>lambdaQuery().eq(PatientRecord::getRecordStatus, recordStatus));
    }

    default List<PatientRecord> findNeedFollowUp(LocalDate endDate) {
        return selectNeedFollowUp(endDate);
    }

    default Page<PatientRecord> findByConditions(Long patientId, Long doctorId, Long diseaseTypeId,
                                                  Integer recordStatus, Page<PatientRecord> page) {
        return selectPageWithRelations(page, patientId, doctorId, diseaseTypeId, recordStatus);
    }
}
