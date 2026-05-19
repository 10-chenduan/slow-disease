package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.domain.dto.PatientDTO;
import com.hospital.domain.entity.Patient;
import com.hospital.mapper.PatientMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 患者服务：负责患者主数据的新增、更新、分页查询与软删除。
 */
@Slf4j
@Service
@Transactional
public class PatientService {
    
    @Autowired
    private PatientMapper patientRepository;
    
    /**
     * 新增患者
     */
    public PatientDTO save(PatientDTO patientDTO) {
        // 兜底生成患者编号（前端未传时）
        if (!StringUtils.hasText(patientDTO.getPatientNo())) {
            patientDTO.setPatientNo("P" + System.currentTimeMillis());
        }
        
        // 检查患者编号是否已存在
        if (patientRepository.findByPatientNo(patientDTO.getPatientNo()).isPresent()) {
            throw new RuntimeException("患者编号已存在");
        }
        
        // 检查身份证号是否已存在
        if (StringUtils.hasText(patientDTO.getIdCard()) && 
            patientRepository.findByIdCard(patientDTO.getIdCard()).isPresent()) {
            throw new RuntimeException("身份证号已存在");
        }
        
        Patient patient = new Patient();
        BeanUtils.copyProperties(patientDTO, patient);
        // 年龄为冗余字段：保存时按出生日期回填，便于列表检索与展示。
        if (patient.getBirthDate() != null) {
            patient.setAge(calcAge(patient.getBirthDate()));
        }
        patient = patientRepository.save(patient);
        
        PatientDTO result = new PatientDTO();
        BeanUtils.copyProperties(patient, result);
        return result;
    }
    
    /**
     * 更新患者信息
     */
    public PatientDTO update(PatientDTO patientDTO) {
        Patient patient = patientRepository.findById(patientDTO.getId())
                .orElseThrow(() -> new RuntimeException("患者不存在"));
        
        // 检查患者编号是否被其他患者使用
        if (StringUtils.hasText(patientDTO.getPatientNo())) {
            patientRepository.findByPatientNo(patientDTO.getPatientNo())
                    .ifPresent(p -> {
                        if (!p.getId().equals(patientDTO.getId())) {
                            throw new RuntimeException("患者编号已被使用");
                        }
                    });
        }
        
        // 按“有值才覆盖”的策略更新字段，避免前端局部提交把旧值清空。
        if (StringUtils.hasText(patientDTO.getName())) {
            patient.setName(patientDTO.getName());
        }
        if (patientDTO.getGender() != null) {
            patient.setGender(patientDTO.getGender());
        }
        if (patientDTO.getBirthDate() != null) {
            patient.setBirthDate(patientDTO.getBirthDate());
        }
        if (StringUtils.hasText(patientDTO.getIdCard())) {
            patient.setIdCard(patientDTO.getIdCard());
        }
        if (StringUtils.hasText(patientDTO.getPhone())) {
            patient.setPhone(patientDTO.getPhone());
        }
        if (StringUtils.hasText(patientDTO.getEmergencyContact())) {
            patient.setEmergencyContact(patientDTO.getEmergencyContact());
        }
        if (StringUtils.hasText(patientDTO.getEmergencyPhone())) {
            patient.setEmergencyPhone(patientDTO.getEmergencyPhone());
        }
        if (StringUtils.hasText(patientDTO.getAddress())) {
            patient.setAddress(patientDTO.getAddress());
        }
        if (StringUtils.hasText(patientDTO.getOccupation())) {
            patient.setOccupation(patientDTO.getOccupation());
        }
        if (StringUtils.hasText(patientDTO.getInsuranceType())) {
            patient.setInsuranceType(patientDTO.getInsuranceType());
        }
        if (StringUtils.hasText(patientDTO.getInsuranceNo())) {
            patient.setInsuranceNo(patientDTO.getInsuranceNo());
        }
        if (StringUtils.hasText(patientDTO.getRemark())) {
            patient.setRemark(patientDTO.getRemark());
        }
        if (patientDTO.getStatus() != null) {
            patient.setStatus(patientDTO.getStatus());
        }
        if (patient.getBirthDate() != null) {
            patient.setAge(calcAge(patient.getBirthDate()));
        }
        patient = patientRepository.save(patient);
        
        PatientDTO result = new PatientDTO();
        BeanUtils.copyProperties(patient, result);
        return result;
    }
    
    /**
     * 根据ID查询患者
     */
    @Transactional(readOnly = true)
    public PatientDTO findById(Long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("患者不存在"));
        
        PatientDTO result = new PatientDTO();
        BeanUtils.copyProperties(patient, result);
        return result;
    }
    
    /**
     * 分页查询患者
     */
    @Transactional(readOnly = true)
    public org.springframework.data.domain.Page<PatientDTO> findPage(String name, String phone, String patientNo,
                                      Integer page, Integer size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<Patient> mpPage = new Page<>(page, size);
        Page<Patient> patientPage = patientRepository.findByConditions(name, phone, patientNo, mpPage);
        return new PageImpl<>(
                patientPage.getRecords().stream().map(patient -> {
                    PatientDTO dto = new PatientDTO();
                    BeanUtils.copyProperties(patient, dto);
                    return dto;
                }).toList(),
                pageable,
                patientPage.getTotal());
    }
    
    /**
     * 删除患者（软删除）
     */
    public void delete(Long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("患者不存在"));
        patient.setStatus(0);
        patientRepository.save(patient);
    }
    
    /**
     * 根据患者编号查询
     */
    @Transactional(readOnly = true)
    public PatientDTO findByPatientNo(String patientNo) {
        Patient patient = patientRepository.findByPatientNo(patientNo)
                .orElseThrow(() -> new RuntimeException("患者不存在"));
        
        PatientDTO result = new PatientDTO();
        BeanUtils.copyProperties(patient, result);
        return result;
    }

    private int calcAge(java.time.LocalDate birthDate) {
        java.time.LocalDate today = java.time.LocalDate.now();
        int age = today.getYear() - birthDate.getYear();
        if (today.getMonthValue() < birthDate.getMonthValue()
                || (today.getMonthValue() == birthDate.getMonthValue()
                    && today.getDayOfMonth() < birthDate.getDayOfMonth())) {
            age--;
        }
        return age;
    }
}

