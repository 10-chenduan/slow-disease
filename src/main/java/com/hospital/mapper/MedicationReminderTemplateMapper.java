package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hospital.domain.entity.MedicationReminderTemplate;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Optional;

/**
 * 数据访问：MedicationReminderTemplateMapper（MyBatis-Plus Mapper，复杂 SQL 见同名 XML）。
 */

@Mapper
public interface MedicationReminderTemplateMapper extends BaseMapper<MedicationReminderTemplate> {

    /** 保存模板（ID 为空插入，否则更新）。 */
    default MedicationReminderTemplate save(MedicationReminderTemplate entity) {
        if (entity.getId() == null) {
            insert(entity);
        } else {
            updateById(entity);
        }
        return entity;
    }

    /** 按主键查询。 */
    default Optional<MedicationReminderTemplate> findById(Long id) {
        return Optional.ofNullable(selectById(id));
    }

    /** 查询启用模板（按排序号、ID 升序）。 */
    default List<MedicationReminderTemplate> findByStatusOrderBySortOrderAscIdAsc(Integer status) {
        return selectList(Wrappers.<MedicationReminderTemplate>lambdaQuery()
                .eq(MedicationReminderTemplate::getStatus, status)
                .orderByAsc(MedicationReminderTemplate::getSortOrder, MedicationReminderTemplate::getId));
    }

    /** 查询全部模板（按排序号、ID 升序）。 */
    default List<MedicationReminderTemplate> findAllByOrderBySortOrderAscIdAsc() {
        return selectList(Wrappers.<MedicationReminderTemplate>lambdaQuery()
                .orderByAsc(MedicationReminderTemplate::getSortOrder, MedicationReminderTemplate::getId));
    }

    /** 按实体删除模板。 */
    default void delete(MedicationReminderTemplate entity) {
        deleteById(entity.getId());
    }
}
