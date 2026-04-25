package com.DoAn1.ManagementService.service;

import java.util.List;
import java.util.UUID;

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
        if (lessonTypeRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException(
                    "Lesson type with name '" + request.getName() + "' already exists");
        }

        LessonType lessonType = LessonType.builder()
                .name(request.getName())
                .lessonTime(request.getLessonTime())
                .build();

        return convertToDTO(lessonTypeRepository.save(lessonType));
    }

    @Transactional(readOnly = true)
    public List<ResLessonTypeDTO> fetchAllLessonTypes() {
        return lessonTypeRepository.findAll().stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResLessonTypeDTO fetchLessonTypeById(UUID id) {
        LessonType lessonType = lessonTypeRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Lesson type with id " + id + " does not exist"));
        return convertToDTO(lessonType);
    }

    @Transactional
    public ResLessonTypeDTO updateLessonType(UUID id, ReqUpdateLessonTypeDTO request) {
        LessonType lessonType = lessonTypeRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Lesson type with id " + id + " does not exist"));

        if (!request.getName().equals(lessonType.getName()) && lessonTypeRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException(
                    "Lesson type with name '" + request.getName() + "' already exists");
        }

        lessonType.setName(request.getName());
        lessonType.setLessonTime(request.getLessonTime());

        return convertToDTO(lessonTypeRepository.save(lessonType));
    }

    @Transactional
    public void deleteLessonType(UUID id) {
        LessonType lessonType = lessonTypeRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Lesson type with id " + id + " does not exist"));
        lessonTypeRepository.delete(lessonType);
    }
}
