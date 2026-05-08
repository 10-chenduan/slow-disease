package com.hospital.service.impl;

import com.hospital.domain.query.DiseaseTypeParam;
import com.hospital.domain.vo.DiseaseTypeVO;
import com.hospital.domain.entity.DiseaseType;
import com.hospital.mapper.DiseaseTypeMapper;
import com.hospital.service.DiseaseTypeService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 病种服务实现。
 * 负责病种字典的维护与参数对象/视图对象转换。
 */

@Service
public class DiseaseTypeServiceImpl implements DiseaseTypeService {

    private final DiseaseTypeMapper diseaseTypeRepository;

    public DiseaseTypeServiceImpl(DiseaseTypeMapper diseaseTypeRepository) {
        this.diseaseTypeRepository = diseaseTypeRepository;
    }

    @Override
    public DiseaseTypeVO save(DiseaseTypeParam param) {
        DiseaseType entity = toEntity(param, new DiseaseType());
        return toVO(diseaseTypeRepository.save(entity));
    }

    @Override
    public DiseaseTypeVO update(DiseaseTypeParam param) {
        if (param.getId() == null) {
            throw new RuntimeException("疾病类型ID不能为空");
        }
        DiseaseType entity = diseaseTypeRepository.findById(param.getId())
                .orElseThrow(() -> new RuntimeException("疾病类型不存在"));
        return toVO(diseaseTypeRepository.save(toEntity(param, entity)));
    }

    @Override
    public DiseaseTypeVO findById(Long id) {
        return toVO(diseaseTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("疾病类型不存在")));
    }

    @Override
    public List<DiseaseTypeVO> findAllActive() {
        return diseaseTypeRepository.findByStatus(1).stream().map(this::toVO).toList();
    }

    @Override
    public List<DiseaseTypeVO> findByCategory(String category) {
        return diseaseTypeRepository.findByCategory(category).stream().map(this::toVO).toList();
    }

    @Override
    public void deleteById(Long id) {
        if (!diseaseTypeRepository.existsById(id)) {
            throw new RuntimeException("疾病类型不存在");
        }
        diseaseTypeRepository.deleteById(id);
    }

    @Override
    public DiseaseTypeVO updateStatus(Long id, Integer status) {
        DiseaseType entity = diseaseTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("疾病类型不存在"));
        entity.setStatus(status);
        return toVO(diseaseTypeRepository.save(entity));
    }

    private DiseaseType toEntity(DiseaseTypeParam param, DiseaseType entity) {
        // 仅维护“可编辑字段”，避免误改数据库自动维护字段（create_time 等）。
        entity.setDiseaseCode(param.getDiseaseCode());
        entity.setDiseaseName(param.getDiseaseName());
        entity.setCategory(param.getCategory());
        entity.setDescription(param.getDescription());
        if (param.getStatus() != null) {
            entity.setStatus(param.getStatus());
        } else if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        return entity;
    }

    private DiseaseTypeVO toVO(DiseaseType entity) {
        DiseaseTypeVO vo = new DiseaseTypeVO();
        vo.setId(entity.getId());
        vo.setDiseaseCode(entity.getDiseaseCode());
        vo.setDiseaseName(entity.getDiseaseName());
        vo.setCategory(entity.getCategory());
        vo.setDescription(entity.getDescription());
        vo.setStatus(entity.getStatus());
        return vo;
    }
}
