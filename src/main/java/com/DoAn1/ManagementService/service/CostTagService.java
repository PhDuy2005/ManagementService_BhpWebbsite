package com.DoAn1.ManagementService.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateCostTagDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateCostTagDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResCostTagDTO;
import com.DoAn1.ManagementService.domain.table.CostTag;
import com.DoAn1.ManagementService.repository.CostTagRepository;
import com.DoAn1.ManagementService.util.error.IdInvalidException;

@Service
public class CostTagService {
    private final CostTagRepository costTagRepository;

    public CostTagService(CostTagRepository costTagRepository) {
        this.costTagRepository = costTagRepository;
    }

    private ResCostTagDTO convertToDTO(CostTag costTag) {
        return ResCostTagDTO.builder()
                .id(costTag.getId())
                .name(costTag.getName())
                .createdAt(costTag.getCreatedAt())
                .updatedAt(costTag.getUpdatedAt())
                .createdBy(costTag.getCreatedBy())
                .updatedBy(costTag.getUpdatedBy())
                .build();
    }

    @Transactional
    public ResCostTagDTO createCostTag(ReqCreateCostTagDTO request) {
        if (costTagRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("Cost tag with name '" + request.getName() + "' already exists");
        }
        CostTag costTag = CostTag.builder().name(request.getName()).build();
        return convertToDTO(costTagRepository.save(costTag));
    }

    @Transactional(readOnly = true)
    public List<ResCostTagDTO> fetchAllCostTags() {
        return costTagRepository.findAll().stream().map(this::convertToDTO).toList();
    }

    @Transactional(readOnly = true)
    public ResCostTagDTO fetchCostTagById(Long id) {
        CostTag costTag = costTagRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Cost tag with id " + id + " does not exist"));
        return convertToDTO(costTag);
    }

    @Transactional
    public ResCostTagDTO updateCostTag(Long id, ReqUpdateCostTagDTO request) {
        CostTag costTag = costTagRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Cost tag with id " + id + " does not exist"));
        if (request.getName() != null && !request.getName().equals(costTag.getName())
                && costTagRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("Cost tag with name '" + request.getName() + "' already exists");
        }
        if (request.getName() != null) {
            costTag.setName(request.getName());
        }
        return convertToDTO(costTagRepository.save(costTag));
    }

    @Transactional
    public void deleteCostTag(Long id) {
        CostTag costTag = costTagRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Cost tag with id " + id + " does not exist"));
        costTagRepository.delete(costTag);
    }
}
