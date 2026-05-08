package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hospital.domain.entity.PatientGroupMember;
import com.hospital.domain.vo.PatientGroupMemberVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 数据访问：PatientGroupMemberMapper（MyBatis-Plus Mapper，复杂 SQL 见同名 XML）。
 */

@Mapper
public interface PatientGroupMemberMapper extends BaseMapper<PatientGroupMember> {

    /** 删除单个分组成员。 */
    @Delete("DELETE FROM patient_group_member WHERE group_id = #{groupId} AND patient_id = #{patientId}")
    int deleteByGroupIdAndPatientId(@Param("groupId") Long groupId, @Param("patientId") Long patientId);

    /** 清空指定分组全部成员。 */
    @Delete("DELETE FROM patient_group_member WHERE group_id = #{groupId}")
    int deleteByGroupId(@Param("groupId") Long groupId);

    /** 统计分组成员数量。 */
    @Select("SELECT COUNT(*) FROM patient_group_member WHERE group_id = #{groupId}")
    Long countByGroupId(@Param("groupId") Long groupId);

    /** 保存成员关系（ID 为空插入，否则更新）。 */
    default PatientGroupMember save(PatientGroupMember entity) {
        if (entity.getId() == null) {
            insert(entity);
        } else {
            updateById(entity);
        }
        return entity;
    }

    /** 查询分组成员列表（按加入时间倒序）。 */
    default List<PatientGroupMember> findByGroupIdOrderByJoinTimeDesc(Long groupId) {
        return selectList(Wrappers.<PatientGroupMember>lambdaQuery()
                .eq(PatientGroupMember::getGroupId, groupId)
                .orderByDesc(PatientGroupMember::getJoinTime));
    }

    /** 查询患者所属分组关系。 */
    default List<PatientGroupMember> findByPatientId(Long patientId) {
        return selectList(Wrappers.<PatientGroupMember>lambdaQuery()
                .eq(PatientGroupMember::getPatientId, patientId));
    }

    /** 判断“分组-患者”关系是否已存在。 */
    default boolean existsByGroupIdAndPatientId(Long groupId, Long patientId) {
        return selectCount(Wrappers.<PatientGroupMember>lambdaQuery()
                .eq(PatientGroupMember::getGroupId, groupId)
                .eq(PatientGroupMember::getPatientId, patientId)) > 0;
    }

    /** 分组成员列表（含患者姓名、编号）。 */
    List<PatientGroupMemberVO> selectMemberDetailByGroupId(@Param("groupId") Long groupId);
}
