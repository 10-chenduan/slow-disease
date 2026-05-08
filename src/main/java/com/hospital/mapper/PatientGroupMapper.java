package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hospital.domain.entity.PatientGroup;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

/**
 * 数据访问：PatientGroupMapper（MyBatis-Plus Mapper，复杂 SQL 见同名 XML）。
 */

@Mapper
public interface PatientGroupMapper extends BaseMapper<PatientGroup> {

    /** 按关键词搜索分组（名称/描述）。 */
    List<PatientGroup> searchByKeyword(@Param("keyword") String keyword);

    /** 保存分组（ID 为空插入，否则更新）。 */
    default PatientGroup save(PatientGroup entity) {
        if (entity.getId() == null) {
            insert(entity);
        } else {
            updateById(entity);
        }
        return entity;
    }

    /** 按主键查询。 */
    default Optional<PatientGroup> findById(Long id) {
        return Optional.ofNullable(selectById(id));
    }

    /** 按医生+状态查询分组，并按创建时间倒序。 */
    default List<PatientGroup> findByDoctorIdAndStatusOrderByCreateTimeDesc(Long doctorId, Integer status) {
        return selectList(Wrappers.<PatientGroup>lambdaQuery()
                .eq(PatientGroup::getDoctorId, doctorId)
                .eq(PatientGroup::getStatus, status)
                .orderByDesc(PatientGroup::getCreateTime));
    }

    /** 按分组类型+状态查询。 */
    default List<PatientGroup> findByGroupTypeAndStatusOrderByCreateTimeDesc(Integer groupType, Integer status) {
        return selectList(Wrappers.<PatientGroup>lambdaQuery()
                .eq(PatientGroup::getGroupType, groupType)
                .eq(PatientGroup::getStatus, status)
                .orderByDesc(PatientGroup::getCreateTime));
    }

    /** 按状态查询所有分组。 */
    default List<PatientGroup> findByStatusOrderByCreateTimeDesc(Integer status) {
        return selectList(Wrappers.<PatientGroup>lambdaQuery()
                .eq(PatientGroup::getStatus, status)
                .orderByDesc(PatientGroup::getCreateTime));
    }
}
