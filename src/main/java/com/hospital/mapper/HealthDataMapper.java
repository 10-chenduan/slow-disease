package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hospital.domain.entity.HealthData;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 数据访问：HealthDataMapper（MyBatis-Plus Mapper，复杂 SQL 见同名 XML）。
 */

@Mapper
public interface HealthDataMapper extends BaseMapper<HealthData> {

    default HealthData save(HealthData entity) {
        if (entity.getId() == null) {
            insert(entity);
        } else {
            updateById(entity);
        }
        return entity;
    }

    default Optional<HealthData> findById(Long id) {
        return Optional.ofNullable(selectById(id));
    }

    default List<HealthData> findAll() {
        return selectList(null);
    }

    default List<HealthData> findByPatientIdAndDataTypeOrderByMeasureTimeDesc(Long patientId, Integer dataType) {
        return selectList(Wrappers.<HealthData>lambdaQuery()
                .eq(HealthData::getPatientId, patientId)
                .eq(HealthData::getDataType, dataType)
                .orderByDesc(HealthData::getMeasureTime));
    }

    default List<HealthData> findByPatientIdOrderByMeasureTimeDesc(Long patientId) {
        return selectList(Wrappers.<HealthData>lambdaQuery()
                .eq(HealthData::getPatientId, patientId)
                .orderByDesc(HealthData::getMeasureTime));
    }

    default List<HealthData> findByPatientIdAndDataTypeAndTimeRange(Long patientId, Integer dataType,
                                                                    LocalDateTime startTime, LocalDateTime endTime) {
        return selectList(Wrappers.<HealthData>lambdaQuery()
                .eq(HealthData::getPatientId, patientId)
                .eq(HealthData::getDataType, dataType)
                .between(HealthData::getMeasureTime, startTime, endTime)
                .orderByAsc(HealthData::getMeasureTime));
    }

    default List<HealthData> findAbnormalData(Long patientId) {
        return selectList(Wrappers.<HealthData>lambdaQuery()
                .eq(HealthData::getPatientId, patientId)
                .in(HealthData::getIsNormal, 2, 3, 4)
                .orderByDesc(HealthData::getMeasureTime));
    }

    default List<HealthData> findRecentData(Long patientId, Integer dataType, LocalDateTime startTime) {
        return selectList(Wrappers.<HealthData>lambdaQuery()
                .eq(HealthData::getPatientId, patientId)
                .eq(dataType != null, HealthData::getDataType, dataType)
                .ge(HealthData::getMeasureTime, startTime)
                .orderByDesc(HealthData::getMeasureTime));
    }
}
