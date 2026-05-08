package com.hospital.service;

import com.hospital.common.security.ApiScopeHelper;
import com.hospital.domain.dto.MedicationReminderInstanceDTO;
import com.hospital.domain.dto.MedicationReminderManualDispatchRequest;
import com.hospital.domain.dto.MedicationReminderManualItemDTO;
import com.hospital.domain.dto.MedicationReminderSubmitDTO;
import com.hospital.domain.entity.MedicationReminderInstance;
import com.hospital.domain.entity.MedicationReminderRule;
import com.hospital.domain.entity.PatientRecord;
import com.hospital.mapper.MedicationReminderInstanceMapper;
import com.hospital.mapper.MedicationReminderRuleMapper;
import com.hospital.mapper.PatientMapper;
import com.hospital.mapper.PatientRecordMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 患者端：查询/回传用药提醒实例
 */
@Slf4j
@Service
public class MedicationReminderInstanceService {

    @Autowired
    private MedicationReminderInstanceMapper instanceRepository;

    @Autowired
    private MedicationReminderRuleMapper ruleRepository;

    @Autowired
    private PatientMapper patientMapper;

    @Autowired
    private PatientRecordMapper patientRecordMapper;

    @Transactional
    public List<MedicationReminderInstanceDTO> findOpenInstancesByPatientId(Long patientId) {
        // 需求：患者端待处理提醒仅保留“当前时间前后 2 小时内”的条目；
        // 超出窗口（包括未来较远的“预期”提醒，以及已过期很久的提醒）直接记为预期未完成并进入历史，且不可再更改。
        LocalDateTime now = LocalDateTime.now();
        Duration window = Duration.ofHours(2);
        List<MedicationReminderInstance> open = instanceRepository.findByPatientIdAndRemindStatus(patientId, 1);

        List<MedicationReminderInstance> keep = new ArrayList<>();
        for (MedicationReminderInstance inst : open) {
            if (inst.getDueTime() == null) {
                keep.add(inst);
                continue;
            }
            // 预期（未到点）提醒：不允许确认，直接记为预期未完成并归入历史
            if (inst.getDueTime().isAfter(now)) {
                inst.setRemindStatus(3);
                inst.setUpdateTime(now);
                instanceRepository.updateById(inst);
                continue;
            }
            Duration delta = Duration.between(now, inst.getDueTime()).abs();
            if (delta.compareTo(window) <= 0) {
                keep.add(inst);
            } else {
                inst.setRemindStatus(3);
                inst.setUpdateTime(now);
                instanceRepository.updateById(inst);
            }
        }

        keep.sort(Comparator.comparing(inst -> {
            if (inst.getDueTime() == null) {
                return Long.MAX_VALUE;
            }
            return Duration.between(now, inst.getDueTime()).abs().toMillis();
        }));

        return keep.stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<MedicationReminderInstanceDTO> findRecentInstancesForAdmin(HttpServletRequest request, Long patientId, Integer limit) {
        int safeLimit = (limit == null || limit <= 0) ? 100 : Math.min(limit, 500);
        Integer ut = ApiScopeHelper.userType(request);
        List<MedicationReminderInstance> raw;
        if (Integer.valueOf(2).equals(ut)) {
            // 医生：仅能看到本人规则产生的回传记录（与工作台口径一致）
            Long doctorPk = ApiScopeHelper.scopedDoctorBizPk(request);
            if (doctorPk == null) {
                return List.of();
            }
            raw = instanceRepository.selectRecentInstancesForDoctor(doctorPk, patientId, safeLimit);
        } else {
            // 管理员：全量最近回传
            raw = patientId == null
                    ? instanceRepository.findTop200ByOrderBySentTimeDesc()
                    : instanceRepository.findByPatientIdOrderBySentTimeDesc(patientId);
        }
        return raw.stream().limit(safeLimit).map(this::toDto).toList();
    }

    /**
     * 患者端：查询本人最近的提醒历史。
     *
     * <p>说明：患者端历史页只关心本人实例，不需要按“规则归属医生”过滤。</p>
     */
    @Transactional(readOnly = true)
    public List<MedicationReminderInstanceDTO> findRecentInstancesForPatient(Long patientId, Integer limit) {
        int safeLimit = (limit == null || limit <= 0) ? 50 : Math.min(limit, 200);
        if (patientId == null) {
            return List.of();
        }
        List<MedicationReminderInstance> raw = instanceRepository.findByPatientIdOrderBySentTimeDesc(patientId);
        return raw.stream().limit(safeLimit).map(this::toDto).toList();
    }

    /**
     * 每位患者「最近一条已发送的用药提醒实例」（按 sentTime 倒序首次命中），用于列表展示当前用药反馈状态。
     */
    @Transactional(readOnly = true)
    public Map<Long, MedicationReminderInstanceDTO> findLatestReminderByPatientIds(Collection<Long> patientIds) {
        if (patientIds == null || patientIds.isEmpty()) {
            return Map.of();
        }
        Set<Long> need = new HashSet<>();
        for (Long id : patientIds) {
            if (id != null) {
                need.add(id);
            }
        }
        if (need.isEmpty()) {
            return Map.of();
        }
        List<MedicationReminderInstance> ordered = instanceRepository.findTop3000ByOrderBySentTimeDesc();
        Map<Long, MedicationReminderInstanceDTO> out = new HashMap<>();
        for (MedicationReminderInstance inst : ordered) {
            Long pid = inst.getPatientId();
            if (pid != null && need.contains(pid) && !out.containsKey(pid)) {
                out.put(pid, toDto(inst));
                if (out.size() == need.size()) {
                    break;
                }
            }
        }
        return out;
    }

    /**
     * 医护/管理员手动下发实例（数据结构同调度引擎），用于演示或补推。
     * <ul>
     *   <li>管理员：可选用任意启用规则</li>
     *   <li>医生：仅可选用本人创建的启用规则（rule.doctorId 一致）</li>
     *   <li>请求体 {@code items} 为空时，按患者首条档案的病种 + 登录身份自动挑选至多 5 条启用规则</li>
     * </ul>
     */
    @Transactional
    public List<MedicationReminderInstanceDTO> manualDispatch(
            HttpServletRequest request,
            MedicationReminderManualDispatchRequest body) {
        if (body == null) {
            throw new IllegalArgumentException("请求体不能为空");
        }
        Long patientId = body.getPatientId();
        if (patientId == null && (body.getPatientNo() == null || body.getPatientNo().isBlank())) {
            throw new IllegalArgumentException("请提供 patientId 或 patientNo");
        }
        if (patientId == null) {
            patientId = patientMapper.findByPatientNo(body.getPatientNo().trim())
                    .orElseThrow(() -> new IllegalArgumentException("患者编号不存在"))
                    .getId();
        } else if (patientMapper.findById(patientId).isEmpty()) {
            throw new IllegalArgumentException("患者不存在");
        }

        Integer ut = ApiScopeHelper.userType(request);
        if (ut == null || (ut != 1 && ut != 2)) {
            throw new IllegalArgumentException("仅管理员或医生可手动下发");
        }

        List<MedicationReminderManualItemDTO> items = body.getItems();
        if (items == null || items.isEmpty()) {
            items = suggestItemsForPatient(request, patientId, ut);
        }
        if (items.isEmpty()) {
            throw new IllegalArgumentException("没有可下发的规则：请检查患者是否有档案病种、是否已有启用的适配规则（医生仅能选本人规则）");
        }
        if (items.size() > 20) {
            throw new IllegalArgumentException("单次最多下发 20 条");
        }

        LocalDateTime now = LocalDateTime.now();
        List<MedicationReminderInstanceDTO> out = new ArrayList<>();
        int idx = 0;
        for (MedicationReminderManualItemDTO it : items) {
            if (it.getRuleId() == null) {
                throw new IllegalArgumentException("ruleId 不能为空");
            }
            MedicationReminderRule rule = ruleRepository.findById(it.getRuleId())
                    .orElseThrow(() -> new IllegalArgumentException("规则不存在: " + it.getRuleId()));
            if (rule.getStatus() == null || rule.getStatus() != 1) {
                throw new IllegalArgumentException("规则未启用: " + rule.getRuleName());
            }
            if (Integer.valueOf(2).equals(ut)) {
                Long self = ApiScopeHelper.scopedDoctorBizPk(request);
                if (self == null || !self.equals(rule.getDoctorId())) {
                    throw new IllegalArgumentException("只能使用本人创建的规则: " + rule.getRuleName());
                }
            }

            LocalDateTime due = it.getDueTime();
            if (due == null) {
                due = now.minusMinutes(50L - idx * 18L);
            }

            MedicationReminderInstance inst = new MedicationReminderInstance();
            inst.setRuleId(rule.getId());
            inst.setPatientId(patientId);
            // cycle_id 列 varchar(36)，须与 Cron 下发一致仅存标准 UUID（不可加前缀）
            inst.setCycleId(UUID.randomUUID().toString());
            inst.setAttemptIndex(1);
            inst.setDueTime(due);
            inst.setSentTime(now);
            inst.setRemindStatus(1);
            inst.setTakenResult(null);
            inst.setPatientSubmitTime(null);
            inst.setCreateTime(now);
            inst.setUpdateTime(now);
            instanceRepository.save(inst);
            out.add(toDto(inst));
            idx++;
        }
        log.info("手动下发用药提醒 {} 条, patientId={}", out.size(), patientId);
        return out;
    }

    private List<MedicationReminderManualItemDTO> suggestItemsForPatient(HttpServletRequest request, Long patientId, Integer ut) {
        List<PatientRecord> recs = patientRecordMapper.findByPatientId(patientId);
        Long diseaseTypeId = recs.stream()
                .map(PatientRecord::getDiseaseTypeId)
                .filter(id -> id != null)
                .findFirst()
                .orElse(null);

        Long doctorPk = ApiScopeHelper.scopedDoctorBizPk(request);

        return ruleRepository.findByStatus(1).stream()
                .filter(r -> Integer.valueOf(1).equals(ut)
                        || (Integer.valueOf(2).equals(ut) && doctorPk != null && doctorPk.equals(r.getDoctorId())))
                .filter(r -> diseaseTypeId == null
                        || r.getDiseaseTypeId() == null
                        || diseaseTypeId.equals(r.getDiseaseTypeId()))
                .sorted(Comparator.comparing(MedicationReminderRule::getId))
                .limit(5)
                .map(r -> {
                    MedicationReminderManualItemDTO d = new MedicationReminderManualItemDTO();
                    d.setRuleId(r.getId());
                    return d;
                })
                .toList();
    }

    public void submit(Long instanceId, MedicationReminderSubmitDTO dto) {
        MedicationReminderInstance instance = instanceRepository.findById(instanceId)
                .orElseThrow(() -> new RuntimeException("提醒实例不存在"));

        if (instance.getRemindStatus() == null || instance.getRemindStatus() != 1) {
            if (Integer.valueOf(3).equals(instance.getRemindStatus())) {
                throw new RuntimeException("已超过确认时限，系统已记为预期未完成，无法更改");
            }
            throw new RuntimeException("该提醒已结束，无法提交");
        }
        if (dto == null || dto.getTakenResult() == null) {
            throw new RuntimeException("takenResult不能为空");
        }

        LocalDateTime now = LocalDateTime.now();
        Integer takenResult = dto.getTakenResult();

        if (takenResult != 1) {
            throw new RuntimeException("用药提醒不支持手动设置“未服药”，请在可确认时段内仅提交“确认已服用”");
        }

        // 已服药：结束整个cycle（只影响该患者的cycle）
        List<MedicationReminderInstance> cycleInstances = instanceRepository.findByCycleIdAndPatientId(
                instance.getCycleId(), instance.getPatientId());

        for (MedicationReminderInstance ci : cycleInstances) {
            ci.setRemindStatus(2);
            ci.setTakenResult(1);
            ci.setPatientSubmitTime(now);
        }
        instanceRepository.saveAll(cycleInstances);
    }

    private MedicationReminderInstanceDTO toDto(MedicationReminderInstance inst) {
        MedicationReminderRule rule = ruleRepository.findById(inst.getRuleId()).orElse(null);
        return new MedicationReminderInstanceDTO(
                inst.getId(),
                inst.getCycleId(),
                inst.getPatientId(),
                inst.getRuleId(),
                rule == null ? null : rule.getMedicationName(),
                rule == null ? null : rule.getDosage(),
                inst.getDueTime(),
                inst.getSentTime(),
                inst.getRemindStatus(),
                inst.getTakenResult(),
                inst.getPatientSubmitTime(),
                inst.getAttemptIndex()
        );
    }
}

