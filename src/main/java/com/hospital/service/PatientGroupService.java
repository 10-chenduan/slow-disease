package com.hospital.service;

import com.hospital.domain.query.PatientGroupParam;
import com.hospital.domain.vo.PatientGroupMemberVO;
import com.hospital.domain.vo.PatientGroupVO;

import java.util.List;

/**
 * 业务服务：PatientGroupService，供 Controller 调用。
 */

public interface PatientGroupService {
    /** 新增患者分组。 */
    PatientGroupVO save(PatientGroupParam group);
    /** 更新患者分组。 */
    PatientGroupVO update(PatientGroupParam group);
    /** 按ID查询分组。 */
    PatientGroupVO findById(Long id);
    /** 查询医生名下分组。 */
    List<PatientGroupVO> findByDoctorId(Long doctorId);
    /** 查询全部启用分组。 */
    List<PatientGroupVO> findAllActive();
    /** 删除分组。 */
    void delete(Long id);
    /** 新增单个分组成员。 */
    PatientGroupMemberVO addMember(Long groupId, Long patientId, String remark);
    /** 移除单个分组成员。 */
    void removeMember(Long groupId, Long patientId);
    /** 查询分组成员列表。 */
    List<PatientGroupMemberVO> findMembersByGroupId(Long groupId);
    /** 查询患者所属分组。 */
    List<PatientGroupMemberVO> findGroupsByPatientId(Long patientId);
    /** 批量新增分组成员。 */
    void batchAddMembers(Long groupId, List<Long> patientIds);
}
