package com.hospital.domain.dto;

import com.hospital.domain.entity.MedicationReminderRule;
import com.hospital.domain.vo.PatientGroupMemberVO;
import lombok.Data;

import java.util.List;

/**
 * 医生端：查看患者档案详情返回对象。
 *
 * <p>在基础 PatientDTO 基础上补充：</p>
 * <ul>
 *   <li>患者当前分组（含分组名称）</li>
 *   <li>患者当前已匹配且启用中的用药提醒规则</li>
 * </ul>
 */
@Data
@lombok.EqualsAndHashCode(callSuper = false)
public class PatientDetailDTO extends PatientDTO {

    /** 患者当前分组（按加入时间倒序；仅返回启用分组，且医生侧会收敛到本人分组）。 */
    private List<PatientGroupMemberVO> currentGroups;

    /** 患者当前启用中的用药提醒规则（匹配规则：分组/病种/年龄范围 + 状态/生效期）。 */
    private List<MedicationReminderRule> enabledMedicationReminders;
}

