package com.hospital.service.impl;

import com.hospital.domain.query.PatientGroupParam;
import com.hospital.domain.vo.PatientGroupMemberVO;
import com.hospital.domain.vo.PatientGroupVO;
import com.hospital.domain.entity.PatientGroup;
import com.hospital.domain.entity.PatientGroupMember;
import com.hospital.mapper.PatientGroupMemberMapper;
import com.hospital.mapper.PatientGroupMapper;
import com.hospital.service.PatientGroupService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 服务实现：PatientGroupServiceImpl，封装领域逻辑与编排。
 */

@Service
@Transactional
public class PatientGroupServiceImpl implements PatientGroupService {

    private final PatientGroupMapper groupRepository;
    private final PatientGroupMemberMapper memberRepository;

    public PatientGroupServiceImpl(PatientGroupMapper groupRepository, PatientGroupMemberMapper memberRepository) {
        this.groupRepository = groupRepository;
        this.memberRepository = memberRepository;
    }

    @Override
    public PatientGroupVO save(PatientGroupParam group) {
        PatientGroup entity = new PatientGroup();
        applyGroupParam(entity, group);
        return toGroupVO(groupRepository.save(entity));
    }

    @Override
    public PatientGroupVO update(PatientGroupParam group) {
        PatientGroup existing = groupRepository.findById(group.getId())
                .orElseThrow(() -> new RuntimeException("分组不存在"));
        applyGroupParam(existing, group);
        Long count = memberRepository.countByGroupId(group.getId());
        existing.setPatientCount(count.intValue());
        return toGroupVO(groupRepository.save(existing));
    }

    @Override
    @Transactional(readOnly = true)
    public PatientGroupVO findById(Long id) {
        return toGroupVO(groupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("分组不存在")));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PatientGroupVO> findByDoctorId(Long doctorId) {
        return groupRepository.findByDoctorIdAndStatusOrderByCreateTimeDesc(doctorId, 1)
                .stream().map(this::toGroupVO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PatientGroupVO> findAllActive() {
        return groupRepository.findByStatusOrderByCreateTimeDesc(1)
                .stream().map(this::toGroupVO).toList();
    }

    @Override
    public void delete(Long id) {
        memberRepository.deleteByGroupId(id);
        groupRepository.deleteById(id);
    }

    @Override
    public PatientGroupMemberVO addMember(Long groupId, Long patientId, String remark) {
        if (memberRepository.existsByGroupIdAndPatientId(groupId, patientId)) {
            throw new RuntimeException("患者已在该分组中");
        }
        PatientGroupMember member = new PatientGroupMember();
        member.setGroupId(groupId);
        member.setPatientId(patientId);
        member.setRemark(remark);
        PatientGroupMember saved = memberRepository.save(member);
        updateGroupPatientCount(groupId);
        return toMemberVO(saved);
    }

    @Override
    public void removeMember(Long groupId, Long patientId) {
        memberRepository.deleteByGroupIdAndPatientId(groupId, patientId);
        updateGroupPatientCount(groupId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PatientGroupMemberVO> findMembersByGroupId(Long groupId) {
        return memberRepository.selectMemberDetailByGroupId(groupId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PatientGroupMemberVO> findGroupsByPatientId(Long patientId) {
        return memberRepository.findByPatientId(patientId).stream().map(this::toMemberVO).toList();
    }

    @Override
    public void batchAddMembers(Long groupId, List<Long> patientIds) {
        for (Long patientId : patientIds) {
            if (!memberRepository.existsByGroupIdAndPatientId(groupId, patientId)) {
                PatientGroupMember member = new PatientGroupMember();
                member.setGroupId(groupId);
                member.setPatientId(patientId);
                memberRepository.save(member);
            }
        }
        updateGroupPatientCount(groupId);
    }

    private void updateGroupPatientCount(Long groupId) {
        Long count = memberRepository.countByGroupId(groupId);
        PatientGroup group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("分组不存在"));
        group.setPatientCount(count.intValue());
        groupRepository.save(group);
    }

    private void applyGroupParam(PatientGroup target, PatientGroupParam group) {
        target.setGroupName(group.getGroupName());
        target.setDescription(group.getDescription());
        target.setGroupType(group.getGroupType() == null ? 4 : group.getGroupType());
        target.setDoctorId(group.getDoctorId());
        target.setColor(group.getColor() == null ? "#409EFF" : group.getColor());
        if (group.getStatus() != null) {
            target.setStatus(group.getStatus());
        }
    }

    private PatientGroupVO toGroupVO(PatientGroup group) {
        PatientGroupVO vo = new PatientGroupVO();
        vo.setId(group.getId());
        vo.setGroupName(group.getGroupName());
        vo.setDescription(group.getDescription());
        vo.setGroupType(group.getGroupType());
        vo.setDoctorId(group.getDoctorId());
        vo.setColor(group.getColor());
        vo.setPatientCount(group.getPatientCount());
        vo.setStatus(group.getStatus());
        return vo;
    }

    private PatientGroupMemberVO toMemberVO(PatientGroupMember member) {
        PatientGroupMemberVO vo = new PatientGroupMemberVO();
        vo.setId(member.getId());
        vo.setGroupId(member.getGroupId());
        vo.setPatientId(member.getPatientId());
        vo.setRemark(member.getRemark());
        vo.setJoinTime(member.getJoinTime());
        return vo;
    }
}
