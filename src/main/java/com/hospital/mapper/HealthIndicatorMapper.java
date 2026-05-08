package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hospital.domain.entity.HealthIndicator;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 数据访问：HealthIndicatorMapper（MyBatis-Plus Mapper，复杂 SQL 见同名 XML）。
 */

@Mapper
public interface HealthIndicatorMapper extends BaseMapper<HealthIndicator> {

    /** 查询某档案某指标类型的最新记录。 */
    List<HealthIndicator> selectLatestByPatientRecordAndType(
            @Param("patientRecordId") Long patientRecordId,
            @Param("indicatorType") Integer indicatorType);

    /** 保存指标（ID 为空插入，否则更新）。 */
    default HealthIndicator save(HealthIndicator entity) {
        if (entity.getId() == null) {
            insert(entity);
        } else {
            updateById(entity);
        }
        return entity;
    }

    /** 按随访记录ID查询指标。 */
    default List<HealthIndicator> findByFollowUpRecordId(Long followUpRecordId) {
        return selectList(Wrappers.<HealthIndicator>lambdaQuery()
                .eq(HealthIndicator::getFollowUpRecordId, followUpRecordId));
    }

    /** 按指标类型查询。 */
    default List<HealthIndicator> findByIndicatorType(Integer indicatorType) {
        return selectList(Wrappers.<HealthIndicator>lambdaQuery()
                .eq(HealthIndicator::getIndicatorType, indicatorType));
    }

    /** 按记录日期查询。 */
    default List<HealthIndicator> findByRecordDate(LocalDate recordDate) {
        return selectList(Wrappers.<HealthIndicator>lambdaQuery()
                .eq(HealthIndicator::getRecordDate, recordDate));
    }

    /** 查询某档案某类型最新指标（代理 XML 查询）。 */
    default List<HealthIndicator> findLatestByPatientRecordAndType(Long patientRecordId, Integer indicatorType) {
        return selectLatestByPatientRecordAndType(patientRecordId, indicatorType);
    }

    /** 按主键查询。 */
    default Optional<HealthIndicator> findById(Long id) {
        return Optional.ofNullable(selectById(id));
    }

    /** 批量保存指标。 */
    default List<HealthIndicator> saveAll(Iterable<HealthIndicator> list) {
        for (HealthIndicator e : list) {
            save(e);
        }
        return null;
    }
}
