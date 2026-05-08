package com.hospital.controller.admin;

import com.hospital.common.response.Result;
import com.hospital.common.security.ApiScopeHelper;
import com.hospital.domain.dto.PatientDetailDTO;
import com.hospital.domain.dto.PatientDTO;
import com.hospital.domain.entity.MedicationReminderRule;
import com.hospital.domain.entity.PatientRecord;
import com.hospital.domain.entity.PatientGroup;
import com.hospital.domain.vo.PatientGroupMemberVO;
import com.hospital.mapper.MedicationReminderRuleMapper;
import com.hospital.mapper.PatientGroupMapper;
import com.hospital.mapper.PatientRecordMapper;
import com.hospital.service.PatientGroupService;
import com.hospital.service.PatientService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 管理端或患者端 REST 接口：PatientController。详情见 Swagger 与路径注解。
 */

@Slf4j
@RestController
@RequestMapping("/admin/patient")
@Tag(name = "患者管理", description = "管理端患者信息接口")
@SecurityRequirement(name = "JWT令牌")
public class PatientController {
    
    @Autowired
    private PatientService patientService;

    @Autowired
    private PatientGroupService patientGroupService;

    @Autowired
    private PatientRecordMapper patientRecordMapper;

    @Autowired
    private MedicationReminderRuleMapper medicationReminderRuleMapper;

    @Autowired
    private PatientGroupMapper patientGroupMapper;
    
    @Operation(summary = "新增患者")
    @PostMapping
    public Result<PatientDTO> save(
            @Parameter(description = "患者信息", required = true) @RequestBody PatientDTO patientDTO) {
        return Result.success(patientService.save(patientDTO));
    }
    
    @Operation(summary = "更新患者信息")
    @PutMapping
    public Result<PatientDTO> update(
            @Parameter(description = "患者信息", required = true) @RequestBody PatientDTO patientDTO) {
        return Result.success(patientService.update(patientDTO));
    }
    
    @Operation(summary = "根据ID查询患者")
    @GetMapping("/{id}")
    public Result<PatientDTO> findById(
            HttpServletRequest request,
            @Parameter(description = "患者ID", required = true, example = "1") @PathVariable Long id) {
        PatientDTO base = patientService.findById(id);

        // 医生侧：收敛到本人分组/本人创建的用药提醒规则（admin 则返回更完整集合）
        Long doctorBizId = null;
        Integer ut = ApiScopeHelper.userType(request);
        if (Integer.valueOf(2).equals(ut)) {
            doctorBizId = ApiScopeHelper.scopedDoctorBizPk(request);
        }

        PatientDetailDTO detail = new PatientDetailDTO();
        detail.setId(base.getId());
        detail.setPatientNo(base.getPatientNo());
        detail.setName(base.getName());
        detail.setGender(base.getGender());
        detail.setBirthDate(base.getBirthDate());
        detail.setAge(base.getAge());
        detail.setIdCard(base.getIdCard());
        detail.setPhone(base.getPhone());
        detail.setEmergencyContact(base.getEmergencyContact());
        detail.setEmergencyPhone(base.getEmergencyPhone());
        detail.setAddress(base.getAddress());
        detail.setOccupation(base.getOccupation());
        detail.setInsuranceType(base.getInsuranceType());
        detail.setInsuranceNo(base.getInsuranceNo());
        detail.setRemark(base.getRemark());
        detail.setStatus(base.getStatus());

        // 1) 患者当前分组（返回分组名称 + 加入时间/备注）
        List<PatientGroupMemberVO> memberVos = patientGroupService.findGroupsByPatientId(id);
        if (memberVos == null) {
            memberVos = List.of();
        }

        // 分组名称 + 状态过滤（仅返回启用分组）
        List<PatientGroupMemberVO> groups = new ArrayList<>();
        for (PatientGroupMemberVO m : memberVos) {
            if (m == null || m.getGroupId() == null) continue;
            Optional<PatientGroup> gOpt = patientGroupMapper.findById(m.getGroupId());
            if (gOpt.isEmpty()) continue;
            PatientGroup g = gOpt.get();
            if (g.getStatus() == null || g.getStatus() != 1) continue;
            if (doctorBizId != null && g.getDoctorId() != null && !doctorBizId.equals(g.getDoctorId())) {
                continue;
            }
            m.setGroupName(g.getGroupName());
            groups.add(m);
        }
        // 加入时间倒序，保证“当前”更符合业务直觉
        groups.sort(Comparator.comparing(PatientGroupMemberVO::getJoinTime,
                Comparator.nullsLast(Comparator.reverseOrder())));
        detail.setCurrentGroups(groups);

        Set<Long> patientGroupIds = groups.stream()
                .map(PatientGroupMemberVO::getGroupId)
                .filter(gid -> gid != null)
                .collect(Collectors.toSet());

        // 2) 患者当前启用档案病种（用于匹配 disease_type_id 规则）
        List<PatientRecord> records = patientRecordMapper.findByPatientId(id);
        PatientRecord currentRecord = null;
        if (records != null && !records.isEmpty()) {
            currentRecord = records.stream()
                    .filter(r -> r.getRecordStatus() != null && r.getRecordStatus() == 1)
                    .sorted(Comparator.comparing(PatientRecord::getDiagnosisDate,
                            Comparator.nullsLast(Comparator.reverseOrder()))
                            .thenComparing(PatientRecord::getCreateTime,
                                    Comparator.nullsLast(Comparator.reverseOrder())))
                    .findFirst()
                    .orElseGet(() -> records.stream()
                            .sorted(Comparator.comparing(PatientRecord::getCreateTime,
                                    Comparator.nullsLast(Comparator.reverseOrder())))
                            .findFirst()
                            .orElse(null));
        }
        Long diseaseTypeId = currentRecord != null ? currentRecord.getDiseaseTypeId() : null;

        // 3) 匹配“启用中的用药提醒规则”：状态=1 + 生效期 + 分组/病种/年龄匹配
        LocalDate today = LocalDate.now();
        Integer age = detail.getAge();

        List<MedicationReminderRule> candidateRules;
        if (doctorBizId != null) {
            candidateRules = medicationReminderRuleMapper.selectList(
                    Wrappers.<MedicationReminderRule>lambdaQuery()
                            .eq(MedicationReminderRule::getDoctorId, doctorBizId)
                            .eq(MedicationReminderRule::getStatus, 1)
            );
        } else {
            candidateRules = medicationReminderRuleMapper.selectList(
                    Wrappers.<MedicationReminderRule>lambdaQuery()
                            .eq(MedicationReminderRule::getStatus, 1)
            );
        }

        if (candidateRules == null) {
            candidateRules = List.of();
        }

        List<MedicationReminderRule> enabledReminders = new ArrayList<>();
        for (MedicationReminderRule r : candidateRules) {
            if (r == null) continue;
            // 生效期过滤
            if (r.getStartDate() != null && r.getStartDate().isAfter(today)) continue;
            if (r.getEndDate() != null && r.getEndDate().isBefore(today)) continue;

            boolean matched = false;
            // 分组命中（优先级最高：patient_group_id 有值则必须命中当前分组）
            if (r.getPatientGroupId() != null) {
                matched = patientGroupIds.contains(r.getPatientGroupId());
            } else {
                // 病种命中
                if (r.getDiseaseTypeId() != null && diseaseTypeId != null) {
                    if (!r.getDiseaseTypeId().equals(diseaseTypeId)) {
                        matched = false;
                    } else {
                        matched = true;
                    }
                } else {
                    // disease_type_id 为 null 表示对任意病种适用
                    matched = true;
                }

                // 年龄范围命中
                if (matched) {
                    if (age != null) {
                        if (r.getMinAge() != null && age < r.getMinAge()) matched = false;
                        if (r.getMaxAge() != null && age > r.getMaxAge()) matched = false;
                    } else {
                        // 没有年龄信息时保守处理：不匹配
                        matched = false;
                    }
                }
            }

            if (matched) {
                enabledReminders.add(r);
            }
        }

        // 可视化展示更友好：按创建时间/ID倒序
        enabledReminders.sort(Comparator.comparing(MedicationReminderRule::getCreateTime,
                Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(MedicationReminderRule::getId, Comparator.nullsLast(Comparator.reverseOrder())));
        detail.setEnabledMedicationReminders(enabledReminders);

        return Result.success(detail);
    }
    
    @Operation(summary = "分页查询患者")
    @GetMapping("/page")
    public Result<Page<PatientDTO>> findPage(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String patientNo,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(patientService.findPage(name, phone, patientNo, page, size));
    }
    
    @Operation(summary = "删除患者")
    @DeleteMapping("/{id}")
    public Result<String> delete(
            @Parameter(description = "患者ID", required = true, example = "1") @PathVariable Long id) {
        patientService.delete(id);
        return Result.success("删除成功", null);
    }
    
    @Operation(summary = "根据患者编号查询")
    @GetMapping("/no/{patientNo}")
    public Result<PatientDTO> findByPatientNo(
            @Parameter(description = "患者编号", required = true, example = "P2024001") @PathVariable String patientNo) {
        return Result.success(patientService.findByPatientNo(patientNo));
    }
}

