package com.DoAn1.ManagementService.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreatePenaltyTagDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdatePenaltyTagDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResPenaltyTagDTO;
import com.DoAn1.ManagementService.domain.table.PenaltyTag;
import com.DoAn1.ManagementService.repository.PenaltyTagRepository;
import com.DoAn1.ManagementService.util.error.IdInvalidException;

@Service
public class PenaltyTagService {
    private static final Logger log = LoggerFactory.getLogger(PenaltyTagService.class);
    private final PenaltyTagRepository penaltyTagRepository;

    public PenaltyTagService(PenaltyTagRepository penaltyTagRepository) {
        this.penaltyTagRepository = penaltyTagRepository;
    }

    private ResPenaltyTagDTO convertToDTO(PenaltyTag penaltyTag) {
        return ResPenaltyTagDTO.builder()
                .id(penaltyTag.getId())
                .name(penaltyTag.getName())
                .description(penaltyTag.getDescription())
                .createdAt(penaltyTag.getCreatedAt())
                .updatedAt(penaltyTag.getUpdatedAt())
                .createdBy(penaltyTag.getCreatedBy())
                .updatedBy(penaltyTag.getUpdatedBy())
                .build();
    }

    @Transactional
    public ResPenaltyTagDTO createPenaltyTag(ReqCreatePenaltyTagDTO request) {
        log.info(">>> Creating penalty tag: name={}", request.getName());
        if (penaltyTagRepository.existsByName(request.getName())) {
            log.warn(">>> Create penalty tag rejected because name already exists: name={}", request.getName());
            throw new IllegalArgumentException("Penalty tag with name '" + request.getName() + "' already exists");
        }
        PenaltyTag penaltyTag = PenaltyTag.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();
        PenaltyTag savedPenaltyTag = penaltyTagRepository.save(penaltyTag);
        log.info(">>> Penalty tag created successfully: id={}, name={}", savedPenaltyTag.getId(),
                savedPenaltyTag.getName());
        return convertToDTO(savedPenaltyTag);
    }

    @Transactional(readOnly = true)
    public List<ResPenaltyTagDTO> fetchAllPenaltyTags() {
        log.debug(">>> Fetching all penalty tags");
        return penaltyTagRepository.findAll().stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResPenaltyTagDTO fetchPenaltyTagById(Long id) {
        log.debug(">>> Fetching penalty tag by id: id={}", id);
        PenaltyTag penaltyTag = penaltyTagRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Penalty tag with id " + id + " does not exist"));
        return convertToDTO(penaltyTag);
    }

    @Transactional
    public ResPenaltyTagDTO updatePenaltyTag(Long id, ReqUpdatePenaltyTagDTO request) {
        log.info(">>> Updating penalty tag: id={}", id);
        PenaltyTag penaltyTag = penaltyTagRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Penalty tag with id " + id + " does not exist"));
        if (request.getName() != null && !request.getName().equals(penaltyTag.getName())
                && penaltyTagRepository.existsByName(request.getName())) {
            log.warn(">>> Update penalty tag rejected because name already exists: id={}, requestedName={}", id,
                    request.getName());
            throw new IllegalArgumentException("Penalty tag with name '" + request.getName() + "' already exists");
        }
        if (request.getName() != null) {
            penaltyTag.setName(request.getName());
        }
        if (request.getDescription() != null) {
            penaltyTag.setDescription(request.getDescription());
        }
        PenaltyTag savedPenaltyTag = penaltyTagRepository.save(penaltyTag);
        log.info(">>> Penalty tag updated successfully: id={}, name={}", savedPenaltyTag.getId(),
                savedPenaltyTag.getName());
        return convertToDTO(savedPenaltyTag);
    }

    @Transactional
    public void deletePenaltyTag(Long id) {
        log.info(">>> Deleting penalty tag: id={}", id);
        PenaltyTag penaltyTag = penaltyTagRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Penalty tag with id " + id + " does not exist"));
        penaltyTagRepository.delete(penaltyTag);
        log.info(">>> Penalty tag deleted successfully: id={}", id);
    }
}
