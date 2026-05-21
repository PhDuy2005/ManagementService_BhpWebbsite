package com.DoAn1.ManagementService.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private static final Logger log = LoggerFactory.getLogger(LearningFileService.class);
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
        log.debug(">>> Resolving grade for learning file: gradeId={}", gradeId);
        return gradeRepository.findById(gradeId)
                .orElseThrow(() -> new IdInvalidException("Grade with id " + gradeId + " does not exist"));
    }

    private void validateDateRange(LocalDate validFrom, LocalDate validTo) {
        if (validTo.isBefore(validFrom)) {
            log.warn(">>> Learning file date range validation failed: validFrom={}, validTo={}", validFrom, validTo);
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
        log.info(">>> Creating learning file: gradeId={}, name={}", request.getGradeId(), request.getName());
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
        LearningFile savedLearningFile = learningFileRepository.save(learningFile);
        log.info(">>> Learning file created successfully: id={}, name={}", savedLearningFile.getId(),
                savedLearningFile.getName());
        return convertToDTO(savedLearningFile);
    }

    @Transactional(readOnly = true)
    public List<ResLearningFileDTO> fetchAllLearningFiles() {
        log.debug(">>> Fetching all learning files");
        return learningFileRepository.findAll().stream().map(this::convertToDTO).toList();
    }

    @Transactional(readOnly = true)
    public ResLearningFileDTO fetchLearningFileById(UUID id) {
        log.debug(">>> Fetching learning file by id: id={}", id);
        LearningFile learningFile = learningFileRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Learning file with id " + id + " does not exist"));
        return convertToDTO(learningFile);
    }

    @Transactional
    public ResLearningFileDTO updateLearningFile(UUID id, ReqUpdateLearningFileDTO request) {
        log.info(">>> Updating learning file: id={}", id);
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

        LearningFile savedLearningFile = learningFileRepository.save(learningFile);
        log.info(">>> Learning file updated successfully: id={}, name={}", savedLearningFile.getId(),
                savedLearningFile.getName());
        return convertToDTO(savedLearningFile);
    }

    @Transactional
    public void deleteLearningFile(UUID id) {
        log.info(">>> Deleting learning file: id={}", id);
        LearningFile learningFile = learningFileRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Learning file with id " + id + " does not exist"));
        learningFileRepository.delete(learningFile);
        log.info(">>> Learning file deleted successfully: id={}", id);
    }

    @Transactional(readOnly = true)
    public List<ResLearningFileDTO> fetchAvailableLearningFilesForStudent(UUID userUuid) {
        log.info(">>> Fetching available learning files for student: userUuid={}", userUuid);
        MaterialAccessService.StudentMaterialAccess access = materialAccessService.resolveStudentMaterialAccess(userUuid);
        log.debug(">>> Learning file material access resolved: userUuid={}, gradeCount={}, accessStartDate={}, accessEndDate={}",
                userUuid, access.gradeIds().size(), access.accessStartDate(), access.accessEndDate());
        return learningFileRepository.findByGradeIdInAndValidFromLessThanEqualAndValidToGreaterThanEqualOrderByValidFromAsc(
                access.gradeIds(), access.accessEndDate(), access.accessStartDate()).stream()
                .map(this::convertToDTO)
                .toList();
    }
}
