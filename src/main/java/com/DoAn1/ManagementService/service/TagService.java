package com.DoAn1.ManagementService.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateTagDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateTagDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResTagDTO;
import com.DoAn1.ManagementService.domain.table.Tag;
import com.DoAn1.ManagementService.repository.TagRepository;
import com.DoAn1.ManagementService.util.error.IdInvalidException;

@Service
public class TagService {
    private final TagRepository tagRepository;

    public TagService(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    private ResTagDTO convertToDTO(Tag tag) {
        return ResTagDTO.builder()
                .id(tag.getId())
                .name(tag.getName())
                .description(tag.getDescription())
                .createdAt(tag.getCreatedAt())
                .updatedAt(tag.getUpdatedAt())
                .createdBy(tag.getCreatedBy())
                .updatedBy(tag.getUpdatedBy())
                .build();
    }

    @Transactional
    public ResTagDTO createTag(ReqCreateTagDTO request) {
        if (tagRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("Tag with name '" + request.getName() + "' already exists");
        }

        Tag tag = Tag.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();
        return convertToDTO(tagRepository.save(tag));
    }

    @Transactional(readOnly = true)
    public List<ResTagDTO> fetchAllTags() {
        return tagRepository.findAll().stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResTagDTO fetchTagById(Long id) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Tag with id " + id + " does not exist"));
        return convertToDTO(tag);
    }

    @Transactional
    public ResTagDTO updateTag(Long id, ReqUpdateTagDTO request) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Tag with id " + id + " does not exist"));

        if (request.getName() != null && !request.getName().equals(tag.getName()) && tagRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("Tag with name '" + request.getName() + "' already exists");
        }
        if (request.getName() != null) {
            tag.setName(request.getName());
        }
        if (request.getDescription() != null) {
            tag.setDescription(request.getDescription());
        }

        return convertToDTO(tagRepository.save(tag));
    }

    @Transactional
    public void deleteTag(Long id) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Tag with id " + id + " does not exist"));
        tagRepository.delete(tag);
    }
}
