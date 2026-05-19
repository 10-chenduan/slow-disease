package com.hospital.service.impl;

import com.hospital.domain.query.DoctorParam;
import com.hospital.domain.vo.DoctorVO;
import com.hospital.domain.entity.Doctor;
import com.hospital.mapper.DoctorMapper;
import com.hospital.service.DoctorService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 服务实现：DoctorServiceImpl，封装领域逻辑与编排。
 */

@Service
public class DoctorServiceImpl implements DoctorService {

    private final DoctorMapper doctorRepository;

    public DoctorServiceImpl(DoctorMapper doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    @Override
    public DoctorVO save(DoctorParam param) {
        Doctor doctor = toEntity(param, new Doctor());
        return toVO(doctorRepository.save(doctor));
    }

    @Override
    public DoctorVO update(DoctorParam param) {
        if (param.getId() == null) {
            throw new RuntimeException("医生ID不能为空");
        }
        Doctor doctor = doctorRepository.findById(param.getId())
                .orElseThrow(() -> new RuntimeException("医生不存在"));
        return toVO(doctorRepository.save(toEntity(param, doctor)));
    }

    @Override
    public DoctorVO findById(Long id) {
        return toVO(doctorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("医生不存在")));
    }

    @Override
    public List<DoctorVO> findAllActive() {
        return doctorRepository.findByStatus(1).stream().map(this::toVO).toList();
    }

    @Override
    public List<DoctorVO> findAllForManagement() {
        return doctorRepository.findAllOrderByIdDesc().stream().map(this::toVO).toList();
    }

    @Override
    public List<DoctorVO> findByDepartment(String department) {
        return doctorRepository.findByDepartment(department).stream().map(this::toVO).toList();
    }

    @Override
    public void deleteSoft(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("医生不存在"));
        doctor.setStatus(0);
        doctorRepository.save(doctor);
    }

    @Override
    public DoctorVO updateStatus(Long id, Integer status) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("医生不存在"));
        doctor.setStatus(status);
        return toVO(doctorRepository.save(doctor));
    }

    private Doctor toEntity(DoctorParam param, Doctor doctor) {
        doctor.setDoctorNo(param.getDoctorNo());
        doctor.setName(param.getName());
        doctor.setGender(param.getGender());
        doctor.setTitle(param.getTitle());
        doctor.setDepartment(param.getDepartment());
        doctor.setPhone(param.getPhone());
        doctor.setEmail(param.getEmail());
        doctor.setSpecialty(param.getSpecialty());
        if (param.getStatus() != null) {
            doctor.setStatus(param.getStatus());
        } else if (doctor.getStatus() == null) {
            doctor.setStatus(1);
        }
        return doctor;
    }

    private DoctorVO toVO(Doctor doctor) {
        DoctorVO vo = new DoctorVO();
        vo.setId(doctor.getId());
        vo.setDoctorNo(doctor.getDoctorNo());
        vo.setName(doctor.getName());
        vo.setGender(doctor.getGender());
        vo.setTitle(doctor.getTitle());
        vo.setDepartment(doctor.getDepartment());
        vo.setPhone(doctor.getPhone());
        vo.setEmail(doctor.getEmail());
        vo.setSpecialty(doctor.getSpecialty());
        vo.setStatus(doctor.getStatus());
        return vo;
    }
}
