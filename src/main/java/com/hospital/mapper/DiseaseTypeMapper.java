package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hospital.domain.entity.DiseaseType;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Optional;

/**
 * 数据访问：DiseaseTypeMapper（MyBatis-Plus Mapper，复杂 SQL 见同名 XML）。
 */

@Mapper
public interface DiseaseTypeMapper extends BaseMapper<DiseaseType> {

    /** 保存病种（ID 为空插入，否则更新）。 */
    default DiseaseType save(DiseaseType entity) {
        if (entity.getId() == null) {
            insert(entity);
        } else {
            updateById(entity);
        }
        return entity;
    }

    /** 按主键查询。 */
    default Optional<DiseaseType> findById(Long id) {
        return Optional.ofNullable(selectById(id));
    }

    /** 按病种编码查询（唯一）。 */
    default Optional<DiseaseType> findByDiseaseCode(String diseaseCode) {
        return Optional.ofNullable(selectOne(Wrappers.<DiseaseType>lambdaQuery().eq(DiseaseType::getDiseaseCode, diseaseCode)));
    }

    /** 模糊匹配病种名称。 */
    default List<DiseaseType> findByDiseaseNameContaining(String diseaseName) {
        return selectList(Wrappers.<DiseaseType>lambdaQuery().like(DiseaseType::getDiseaseName, diseaseName));
    }

    /** 按病种分类查询。 */
    default List<DiseaseType> findByCategory(String category) {
        return selectList(Wrappers.<DiseaseType>lambdaQuery().eq(DiseaseType::getCategory, category));
    }

    /** 按状态查询。 */
    default List<DiseaseType> findByStatus(Integer status) {
        return selectList(Wrappers.<DiseaseType>lambdaQuery().eq(DiseaseType::getStatus, status));
    }

    /** 判断主键是否存在。 */
    default boolean existsById(Long id) {
        return selectById(id) != null;
    }
}
