package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hospital.domain.entity.MedicationRecord;
import org.apache.ibatis.annotations.Mapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 数据访问：MedicationRecordMapper（MyBatis-Plus Mapper，复杂 SQL 见同名 XML）。
 */

@Mapper
public interface MedicationRecordMapper extends BaseMapper<MedicationRecord> {

    /** 保存用药记录（ID 为空插入，否则更新）。 */
    default MedicationRecord save(MedicationRecord entity) {
        if (entity.getId() == null) {
            insert(entity);
        } else {
            updateById(entity);
        }
        return entity;
    }

    /** 按主键查询。 */
    default Optional<MedicationRecord> findById(Long id) {
        return Optional.ofNullable(selectById(id));
    }

    /** 按随访记录ID查询关联用药方案。 */
    default List<MedicationRecord> findByFollowUpRecordId(Long followUpRecordId) {
        return selectList(Wrappers.<MedicationRecord>lambdaQuery()
                .eq(MedicationRecord::getFollowUpRecordId, followUpRecordId));
    }

    /** 按用药状态查询。 */
    default List<MedicationRecord> findByMedicationStatus(Integer medicationStatus) {
        return selectList(Wrappers.<MedicationRecord>lambdaQuery()
                .eq(MedicationRecord::getMedicationStatus, medicationStatus));
    }

    /** 批量保存用药记录。 */
    default List<MedicationRecord> saveAll(Iterable<MedicationRecord> records) {
        List<MedicationRecord> result = new ArrayList<>();
        for (MedicationRecord r : records) {
            result.add(save(r));
        }
        return result;
    }
}
