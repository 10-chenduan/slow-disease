package com.hospital.service;

import com.hospital.domain.entity.MedicationReminderTemplate;
import com.hospital.mapper.MedicationReminderTemplateMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * 业务服务：MedicationReminderTemplateService，供 Controller 调用。
 */

@Service
@Transactional
public class MedicationReminderTemplateService {

    @Autowired
    private MedicationReminderTemplateMapper templateRepository;

    /**
     * 新增提醒模板。
     * 会补齐默认值（状态、排序、重复间隔、最大重复次数）。
     */
    public MedicationReminderTemplate create(MedicationReminderTemplate template) {
        if (template.getStatus() == null) {
            template.setStatus(1);
        }
        if (template.getSortOrder() == null) {
            template.setSortOrder(0);
        }
        if (template.getRepeatIntervalMinutes() == null) {
            template.setRepeatIntervalMinutes(30);
        }
        if (template.getMaxRepeatCount() == null) {
            template.setMaxRepeatCount(3);
        }
        return templateRepository.save(template);
    }

    /**
     * 更新提醒模板（按ID覆盖可编辑字段）。
     */
    public MedicationReminderTemplate update(MedicationReminderTemplate template) {
        Long id = Objects.requireNonNull(template.getId(), "模板ID不能为空");
        MedicationReminderTemplate existing = templateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("模板不存在"));

        existing.setTemplateName(template.getTemplateName());
        existing.setMedicationName(template.getMedicationName());
        existing.setDosage(template.getDosage());
        existing.setCronExpression(template.getCronExpression());
        existing.setDiseaseTypeId(template.getDiseaseTypeId());
        existing.setRiskLevel(template.getRiskLevel());
        existing.setRepeatIntervalMinutes(template.getRepeatIntervalMinutes());
        existing.setMaxRepeatCount(template.getMaxRepeatCount());
        existing.setSortOrder(template.getSortOrder());
        existing.setStatus(template.getStatus());

        return templateRepository.save(existing);
    }

    @Transactional(readOnly = true)
    /** 查询全部模板（含停用）。 */
    public List<MedicationReminderTemplate> findAll() {
        return templateRepository.findAllByOrderBySortOrderAscIdAsc();
    }

    @Transactional(readOnly = true)
    /** 查询启用模板。 */
    public List<MedicationReminderTemplate> findActive() {
        return templateRepository.findByStatusOrderBySortOrderAscIdAsc(1);
    }

    /** 删除模板。 */
    public void delete(Long id) {
        Long templateId = Objects.requireNonNull(id, "模板ID不能为空");
        MedicationReminderTemplate existing = templateRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("模板不存在"));
        templateRepository.delete(Objects.requireNonNull(existing));
    }
}

