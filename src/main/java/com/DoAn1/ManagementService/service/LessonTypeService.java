package com.DoAn1.ManagementService.service;

import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateLessonTypeDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateLessonTypeDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResLessonTypeDTO;
import com.DoAn1.ManagementService.domain.table.LessonType;
import com.DoAn1.ManagementService.repository.LessonTypeRepository;
import com.DoAn1.ManagementService.util.error.IdInvalidException;

@Service
public class LessonTypeService {
    private static final Logger log = LoggerFactory.getLogger(LessonTypeService.class);

    private final LessonTypeRepository lessonTypeRepository;

    public LessonTypeService(LessonTypeRepository lessonTypeRepository) {
        this.lessonTypeRepository = lessonTypeRepository;
    }

    private ResLessonTypeDTO convertToDTO(LessonType lessonType) {
        if (lessonType == null) {
            return null;
        }

        return ResLessonTypeDTO.builder()
                .id(lessonType.getId())
                .name(lessonType.getName())
                .lessonTime(lessonType.getLessonTime())
                .createdAt(lessonType.getCreatedAt())
                .updatedAt(lessonType.getUpdatedAt())
                .createdBy(lessonType.getCreatedBy())
                .updatedBy(lessonType.getUpdatedBy())
                .build();
    }

    @Transactional
    public ResLessonTypeDTO createLessonType(ReqCreateLessonTypeDTO request) {
        log.info(">>> Creating lesson type: name={}, lessonTime={}", request.getName(), request.getLessonTime());
        if (lessonTypeRepository.existsByName(request.getName())) {
            log.warn(">>> Create lesson type rejected because name already exists: name={}", request.getName());
            throw new IllegalArgumentException(
                    "Lesson type with name '" + request.getName() + "' already exists");
        }

        LessonType lessonType = LessonType.builder()
                .name(request.getName())
                .lessonTime(request.getLessonTime())
                .build();

        LessonType savedLessonType = lessonTypeRepository.save(lessonType);
        log.info(">>> Lesson type created successfully: lessonTypeId={}, name={}", savedLessonType.getId(),
                savedLessonType.getName());
        return convertToDTO(savedLessonType);
    }

    @Transactional(readOnly = true)
    public List<ResLessonTypeDTO> fetchAllLessonTypes() {
        log.debug(">>> Fetching all lesson types");
        return lessonTypeRepository.findAll().stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResLessonTypeDTO fetchLessonTypeById(UUID id) {
        log.debug(">>> Fetching lesson type by id={}", id);
        LessonType lessonType = lessonTypeRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Lesson type with id " + id + " does not exist"));
        return convertToDTO(lessonType);
    }

    @Transactional
    public ResLessonTypeDTO updateLessonType(UUID id, ReqUpdateLessonTypeDTO request) {
        log.info(">>> Updating lesson type: lessonTypeId={}, newName={}, newLessonTime={}", id, request.getName(),
                request.getLessonTime());
        LessonType lessonType = lessonTypeRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Lesson type with id " + id + " does not exist"));

        if (!request.getName().equals(lessonType.getName()) && lessonTypeRepository.existsByName(request.getName())) {
            log.warn(">>> Update lesson type rejected because name already exists: lessonTypeId={}, name={}", id,
                    request.getName());
            throw new IllegalArgumentException(
                    "Lesson type with name '" + request.getName() + "' already exists");
        }

        lessonType.setName(request.getName());
        lessonType.setLessonTime(request.getLessonTime());

        LessonType savedLessonType = lessonTypeRepository.save(lessonType);
        log.info(">>> Lesson type updated successfully: lessonTypeId={}, name={}", savedLessonType.getId(),
                savedLessonType.getName());
        return convertToDTO(savedLessonType);
    }

    @Transactional
    public void deleteLessonType(UUID id) {
        log.info(">>> Deleting lesson type: lessonTypeId={}", id);
        LessonType lessonType = lessonTypeRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Lesson type with id " + id + " does not exist"));
        lessonTypeRepository.delete(lessonType);
        log.info(">>> Lesson type deleted successfully: lessonTypeId={}, name={}", lessonType.getId(),
                lessonType.getName());
    }
}
