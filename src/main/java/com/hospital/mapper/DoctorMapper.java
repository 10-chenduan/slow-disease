package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hospital.domain.entity.Doctor;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Optional;

/**
 * 数据访问：DoctorMapper（MyBatis-Plus Mapper，复杂 SQL 见同名 XML）。
 */

@Mapper
public interface DoctorMapper extends BaseMapper<Doctor> {

    /** 保存医生（ID 为空插入，否则更新）。 */
    default Doctor save(Doctor entity) {
        if (entity.getId() == null) {
            insert(entity);
        } else {
            updateById(entity);
        }
        return entity;
    }

    /** 按主键查询。 */
    default Optional<Doctor> findById(Long id) {
        return Optional.ofNullable(selectById(id));
    }

    /** 按工号查询（唯一）。 */
    default Optional<Doctor> findByDoctorNo(String doctorNo) {
        return Optional.ofNullable(selectOne(Wrappers.<Doctor>lambdaQuery().eq(Doctor::getDoctorNo, doctorNo)));
    }

    /** 按姓名模糊查询。 */
    default List<Doctor> findByNameContaining(String name) {
        return selectList(Wrappers.<Doctor>lambdaQuery().like(Doctor::getName, name));
    }

    /** 按科室查询。 */
    default List<Doctor> findByDepartment(String department) {
        return selectList(Wrappers.<Doctor>lambdaQuery().eq(Doctor::getDepartment, department));
    }

    /** 按状态查询。 */
    default List<Doctor> findByStatus(Integer status) {
        return selectList(Wrappers.<Doctor>lambdaQuery().eq(Doctor::getStatus, status));
    }

    /** 全部医生（含停用），供科室主任管理页使用。 */
    default List<Doctor> findAllOrderByIdDesc() {
        return selectList(Wrappers.<Doctor>lambdaQuery().orderByDesc(Doctor::getId));
    }

    /** 判断主键是否存在。 */
    default boolean existsById(Long id) {
        return selectById(id) != null;
    }
}
