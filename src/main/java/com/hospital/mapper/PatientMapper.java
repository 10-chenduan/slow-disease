package com.hospital.mapper;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.domain.entity.Patient;
import org.apache.ibatis.annotations.Mapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 数据访问：PatientMapper（MyBatis-Plus Mapper，复杂 SQL 见同名 XML）。
 */

@Mapper
public interface PatientMapper extends BaseMapper<Patient> {

    default Patient save(Patient entity) {
        if (entity.getId() == null) {
            insert(entity);
        } else {
            updateById(entity);
        }
        return entity;
    }

    default Optional<Patient> findById(Long id) {
        return Optional.ofNullable(selectById(id));
    }

    default Optional<Patient> findByPatientNo(String patientNo) {
        return Optional.ofNullable(selectOne(Wrappers.<Patient>lambdaQuery().eq(Patient::getPatientNo, patientNo)));
    }

    default List<Patient> findByNameContaining(String name) {
        return selectList(Wrappers.<Patient>lambdaQuery().like(Patient::getName, name));
    }

    default Optional<Patient> findByIdCard(String idCard) {
        return Optional.ofNullable(selectOne(Wrappers.<Patient>lambdaQuery().eq(Patient::getIdCard, idCard)));
    }

    default List<Patient> findByPhone(String phone) {
        return selectList(Wrappers.<Patient>lambdaQuery().eq(Patient::getPhone, phone));
    }

    default List<Patient> findAllById(Iterable<Long> ids) {
        List<Long> list = new ArrayList<>();
        ids.forEach(list::add);
        return selectBatchIds(list);
    }

    default List<Patient> findAll() {
        return selectList(null);
    }

    default Page<Patient> findByConditions(String name, String phone, String patientNo, Page<Patient> page) {
        var w = Wrappers.<Patient>lambdaQuery();
        if (StrUtil.isNotBlank(name)) {
            w.like(Patient::getName, name);
        }
        if (StrUtil.isNotBlank(phone)) {
            w.like(Patient::getPhone, phone);
        }
        if (StrUtil.isNotBlank(patientNo)) {
            w.like(Patient::getPatientNo, patientNo);
        }
        w.eq(Patient::getStatus, 1);
        return selectPage(page, w);
    }
}
