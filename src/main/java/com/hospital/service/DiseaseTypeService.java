package com.hospital.service;

import com.hospital.domain.query.DiseaseTypeParam;
import com.hospital.domain.vo.DiseaseTypeVO;

import java.util.List;

/**
 * 业务服务：DiseaseTypeService，供 Controller 调用。
 */

public interface DiseaseTypeService {
    /** 新增病种。 */
    DiseaseTypeVO save(DiseaseTypeParam param);
    /** 更新病种。 */
    DiseaseTypeVO update(DiseaseTypeParam param);
    /** 按ID查询病种。 */
    DiseaseTypeVO findById(Long id);
    /** 查询全部启用病种。 */
    List<DiseaseTypeVO> findAllActive();
    /** 按分类查询病种。 */
    List<DiseaseTypeVO> findByCategory(String category);
    /** 删除病种。 */
    void deleteById(Long id);
    /** 更新病种状态。 */
    DiseaseTypeVO updateStatus(Long id, Integer status);
}
