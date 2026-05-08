package com.hospital.service;

import com.hospital.domain.query.DoctorParam;
import com.hospital.domain.vo.DoctorVO;

import java.util.List;

/**
 * 业务服务：DoctorService，供 Controller 调用。
 */

public interface DoctorService {
    /** 新增医生。 */
    DoctorVO save(DoctorParam param);
    /** 更新医生。 */
    DoctorVO update(DoctorParam param);
    /** 按ID查询医生。 */
    DoctorVO findById(Long id);
    /** 查询全部在职医生。 */
    List<DoctorVO> findAllActive();
    /** 按科室查询医生。 */
    List<DoctorVO> findByDepartment(String department);
    /** 软删除医生。 */
    void deleteSoft(Long id);
    /** 更新医生状态。 */
    DoctorVO updateStatus(Long id, Integer status);
}
