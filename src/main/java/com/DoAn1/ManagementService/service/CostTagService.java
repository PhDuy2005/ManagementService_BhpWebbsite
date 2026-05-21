package com.DoAn1.ManagementService.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private static final Logger log = LoggerFactory.getLogger(CostTagService.class);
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
        log.info(">>> Creating cost tag: name={}", request.getName());
        if (costTagRepository.existsByName(request.getName())) {
            log.warn(">>> Create cost tag rejected because name already exists: name={}", request.getName());
            throw new IllegalArgumentException("Cost tag with name '" + request.getName() + "' already exists");
        }
        CostTag costTag = CostTag.builder().name(request.getName()).build();
        CostTag savedCostTag = costTagRepository.save(costTag);
        log.info(">>> Cost tag created successfully: id={}, name={}", savedCostTag.getId(), savedCostTag.getName());
        return convertToDTO(savedCostTag);
    }

    @Transactional(readOnly = true)
    public List<ResCostTagDTO> fetchAllCostTags() {
        log.debug(">>> Fetching all cost tags");
        return costTagRepository.findAll().stream().map(this::convertToDTO).toList();
    }

    @Transactional(readOnly = true)
    public ResCostTagDTO fetchCostTagById(Long id) {
        log.debug(">>> Fetching cost tag by id: id={}", id);
        CostTag costTag = costTagRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Cost tag with id " + id + " does not exist"));
        return convertToDTO(costTag);
    }

    @Transactional
    public ResCostTagDTO updateCostTag(Long id, ReqUpdateCostTagDTO request) {
        log.info(">>> Updating cost tag: id={}", id);
        CostTag costTag = costTagRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Cost tag with id " + id + " does not exist"));
        if (request.getName() != null && !request.getName().equals(costTag.getName())
                && costTagRepository.existsByName(request.getName())) {
            log.warn(">>> Update cost tag rejected because name already exists: id={}, requestedName={}", id,
                    request.getName());
            throw new IllegalArgumentException("Cost tag with name '" + request.getName() + "' already exists");
        }
        if (request.getName() != null) {
            costTag.setName(request.getName());
        }
        CostTag savedCostTag = costTagRepository.save(costTag);
        log.info(">>> Cost tag updated successfully: id={}, name={}", savedCostTag.getId(), savedCostTag.getName());
        return convertToDTO(savedCostTag);
    }

    @Transactional
    public void deleteCostTag(Long id) {
        log.info(">>> Deleting cost tag: id={}", id);
        CostTag costTag = costTagRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Cost tag with id " + id + " does not exist"));
        costTagRepository.delete(costTag);
        log.info(">>> Cost tag deleted successfully: id={}", id);
    }
}
