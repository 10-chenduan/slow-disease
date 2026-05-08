package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hospital.domain.entity.MedicationReminderRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Optional;

/**
 * 数据访问：MedicationReminderRuleMapper（MyBatis-Plus Mapper，复杂 SQL 见同名 XML）。
 */

@Mapper
public interface MedicationReminderRuleMapper extends BaseMapper<MedicationReminderRule> {

    /** 按状态统计规则数量（看板统计使用）。 */
    @Select("SELECT COUNT(*) FROM medication_reminder_rule WHERE status = #{status}")
    long countByStatus(@Param("status") Integer status);

    /** 保存规则（ID 为空插入，否则更新）。 */
    default MedicationReminderRule save(MedicationReminderRule entity) {
        if (entity.getId() == null) {
            insert(entity);
        } else {
            updateById(entity);
        }
        return entity;
    }

    /** 按主键查询。 */
    default Optional<MedicationReminderRule> findById(Long id) {
        return Optional.ofNullable(selectById(id));
    }

    /** 按状态查询规则。 */
    default List<MedicationReminderRule> findByStatus(Integer status) {
        return selectList(Wrappers.<MedicationReminderRule>lambdaQuery()
                .eq(MedicationReminderRule::getStatus, status));
    }

    /** 查询全部规则。 */
    default List<MedicationReminderRule> findAll() {
        return selectList(null);
    }

    /** 按实体删除规则。 */
    default void delete(MedicationReminderRule entity) {
        deleteById(entity.getId());
    }
}
