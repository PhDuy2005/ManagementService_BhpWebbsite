package com.DoAn1.ManagementService.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateLearningFileDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateLearningFileDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResGradeDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResLearningFileDTO;
import com.DoAn1.ManagementService.domain.table.Grade;
import com.DoAn1.ManagementService.domain.table.LearningFile;
import com.DoAn1.ManagementService.repository.GradeRepository;
import com.DoAn1.ManagementService.repository.LearningFileRepository;
import com.DoAn1.ManagementService.util.error.IdInvalidException;

@Service
public class LearningFileService {
    private final LearningFileRepository learningFileRepository;
    private final GradeRepository gradeRepository;
    private final MaterialAccessService materialAccessService;

    public LearningFileService(LearningFileRepository learningFileRepository, GradeRepository gradeRepository,
            MaterialAccessService materialAccessService) {
        this.learningFileRepository = learningFileRepository;
        this.gradeRepository = gradeRepository;
        this.materialAccessService = materialAccessService;
    }

    private Grade resolveGrade(Long gradeId) {
        return gradeRepository.findById(gradeId)
                .orElseThrow(() -> new IdInvalidException("Grade with id " + gradeId + " does not exist"));
    }

    private void validateDateRange(LocalDate validFrom, LocalDate validTo) {
        if (validTo.isBefore(validFrom)) {
            throw new IllegalArgumentException("validTo khong duoc nho hon validFrom");
        }
    }

    private ResLearningFileDTO convertToDTO(LearningFile learningFile) {
        return ResLearningFileDTO.builder()
                .id(learningFile.getId())
                .name(learningFile.getName())
                .grade(ResGradeDTO.builder()
                        .id(learningFile.getGrade().getId())
                        .name(learningFile.getGrade().getName())
                        .build())
                .overview(learningFile.getOverview())
                .chapter(learningFile.getChapter())
                .link(learningFile.getLink())
                .validFrom(learningFile.getValidFrom())
                .validTo(learningFile.getValidTo())
                .createdAt(learningFile.getCreatedAt())
                .updatedAt(learningFile.getUpdatedAt())
                .createdBy(learningFile.getCreatedBy())
                .updatedBy(learningFile.getUpdatedBy())
                .build();
    }

    @Transactional
    public ResLearningFileDTO createLearningFile(ReqCreateLearningFileDTO request) {
        validateDateRange(request.getValidFrom(), request.getValidTo());

        LearningFile learningFile = LearningFile.builder()
                .name(request.getName())
                .grade(resolveGrade(request.getGradeId()))
                .overview(request.getOverview())
                .chapter(request.getChapter())
                .link(request.getLink())
                .validFrom(request.getValidFrom())
                .validTo(request.getValidTo())
                .build();
        return convertToDTO(learningFileRepository.save(learningFile));
    }

    @Transactional(readOnly = true)
    public List<ResLearningFileDTO> fetchAllLearningFiles() {
        return learningFileRepository.findAll().stream().map(this::convertToDTO).toList();
    }

    @Transactional(readOnly = true)
    public ResLearningFileDTO fetchLearningFileById(UUID id) {
        LearningFile learningFile = learningFileRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Learning file with id " + id + " does not exist"));
        return convertToDTO(learningFile);
    }

    @Transactional
    public ResLearningFileDTO updateLearningFile(UUID id, ReqUpdateLearningFileDTO request) {
        LearningFile learningFile = learningFileRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Learning file with id " + id + " does not exist"));

        LocalDate nextValidFrom = request.getValidFrom() != null ? request.getValidFrom() : learningFile.getValidFrom();
        LocalDate nextValidTo = request.getValidTo() != null ? request.getValidTo() : learningFile.getValidTo();
        validateDateRange(nextValidFrom, nextValidTo);

        if (request.getName() != null) {
            learningFile.setName(request.getName());
        }
        if (request.getGradeId() != null) {
            learningFile.setGrade(resolveGrade(request.getGradeId()));
        }
        if (request.getOverview() != null) {
            learningFile.setOverview(request.getOverview());
        }
        if (request.getChapter() != null) {
            learningFile.setChapter(request.getChapter());
        }
        if (request.getLink() != null) {
            learningFile.setLink(request.getLink());
        }
        learningFile.setValidFrom(nextValidFrom);
        learningFile.setValidTo(nextValidTo);

        return convertToDTO(learningFileRepository.save(learningFile));
    }

    @Transactional
    public void deleteLearningFile(UUID id) {
        LearningFile learningFile = learningFileRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Learning file with id " + id + " does not exist"));
        learningFileRepository.delete(learningFile);
    }

    @Transactional(readOnly = true)
    public List<ResLearningFileDTO> fetchAvailableLearningFilesForStudent(UUID userUuid) {
        MaterialAccessService.StudentMaterialAccess access = materialAccessService.resolveStudentMaterialAccess(userUuid);
        return learningFileRepository.findByGradeIdInAndValidFromLessThanEqualAndValidToGreaterThanEqualOrderByValidFromAsc(
                access.gradeIds(), access.accessEndDate(), access.accessStartDate()).stream()
                .map(this::convertToDTO)
                .toList();
    }
}
