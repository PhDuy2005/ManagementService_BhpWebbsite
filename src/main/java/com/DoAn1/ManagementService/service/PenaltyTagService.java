package com.DoAn1.ManagementService.service;

import java.util.List;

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
        if (penaltyTagRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("Penalty tag with name '" + request.getName() + "' already exists");
        }
        PenaltyTag penaltyTag = PenaltyTag.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();
        return convertToDTO(penaltyTagRepository.save(penaltyTag));
    }

    @Transactional(readOnly = true)
    public List<ResPenaltyTagDTO> fetchAllPenaltyTags() {
        return penaltyTagRepository.findAll().stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResPenaltyTagDTO fetchPenaltyTagById(Long id) {
        PenaltyTag penaltyTag = penaltyTagRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Penalty tag with id " + id + " does not exist"));
        return convertToDTO(penaltyTag);
    }

    @Transactional
    public ResPenaltyTagDTO updatePenaltyTag(Long id, ReqUpdatePenaltyTagDTO request) {
        PenaltyTag penaltyTag = penaltyTagRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Penalty tag with id " + id + " does not exist"));
        if (request.getName() != null && !request.getName().equals(penaltyTag.getName())
                && penaltyTagRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("Penalty tag with name '" + request.getName() + "' already exists");
        }
        if (request.getName() != null) {
            penaltyTag.setName(request.getName());
        }
        if (request.getDescription() != null) {
            penaltyTag.setDescription(request.getDescription());
        }
        return convertToDTO(penaltyTagRepository.save(penaltyTag));
    }

    @Transactional
    public void deletePenaltyTag(Long id) {
        PenaltyTag penaltyTag = penaltyTagRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Penalty tag with id " + id + " does not exist"));
        penaltyTagRepository.delete(penaltyTag);
    }
}
