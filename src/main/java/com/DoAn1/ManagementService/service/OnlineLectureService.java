package com.DoAn1.ManagementService.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateOnlineLectureDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateOnlineLectureDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResGradeDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResOnlineLectureDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResStudyWeekDTO;
import com.DoAn1.ManagementService.domain.table.Grade;
import com.DoAn1.ManagementService.domain.table.OnlineLecture;
import com.DoAn1.ManagementService.domain.table.StudyWeek;
import com.DoAn1.ManagementService.repository.GradeRepository;
import com.DoAn1.ManagementService.repository.OnlineLectureRepository;
import com.DoAn1.ManagementService.repository.StudyWeekRepository;
import com.DoAn1.ManagementService.util.error.IdInvalidException;

@Service
public class OnlineLectureService {
    private final OnlineLectureRepository onlineLectureRepository;
    private final StudyWeekRepository studyWeekRepository;
    private final GradeRepository gradeRepository;
    private final MaterialAccessService materialAccessService;

    public OnlineLectureService(OnlineLectureRepository onlineLectureRepository, StudyWeekRepository studyWeekRepository,
            GradeRepository gradeRepository, MaterialAccessService materialAccessService) {
        this.onlineLectureRepository = onlineLectureRepository;
        this.studyWeekRepository = studyWeekRepository;
        this.gradeRepository = gradeRepository;
        this.materialAccessService = materialAccessService;
    }

    private StudyWeek resolveStudyWeek(UUID studyWeekId) {
        return studyWeekRepository.findById(studyWeekId)
                .orElseThrow(() -> new IdInvalidException("Study week with id " + studyWeekId + " does not exist"));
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

    private ResOnlineLectureDTO convertToDTO(OnlineLecture onlineLecture) {
        return ResOnlineLectureDTO.builder()
                .id(onlineLecture.getId())
                .studyWeek(ResStudyWeekDTO.builder()
                        .id(onlineLecture.getStudyWeek().getId())
                        .weekNumber(onlineLecture.getStudyWeek().getWeekNumber())
                        .schoolYear(onlineLecture.getStudyWeek().getSchoolYear())
                        .startDate(onlineLecture.getStudyWeek().getStartDate())
                        .endDate(onlineLecture.getStudyWeek().getEndDate())
                        .createdAt(onlineLecture.getStudyWeek().getCreatedAt())
                        .updatedAt(onlineLecture.getStudyWeek().getUpdatedAt())
                        .createdBy(onlineLecture.getStudyWeek().getCreatedBy())
                        .updatedBy(onlineLecture.getStudyWeek().getUpdatedBy())
                        .build())
                .grade(ResGradeDTO.builder()
                        .id(onlineLecture.getGrade().getId())
                        .name(onlineLecture.getGrade().getName())
                        .build())
                .name(onlineLecture.getName())
                .overview(onlineLecture.getOverview())
                .link(onlineLecture.getLink())
                .validFrom(onlineLecture.getValidFrom())
                .validTo(onlineLecture.getValidTo())
                .createdAt(onlineLecture.getCreatedAt())
                .updatedAt(onlineLecture.getUpdatedAt())
                .createdBy(onlineLecture.getCreatedBy())
                .updatedBy(onlineLecture.getUpdatedBy())
                .build();
    }

    @Transactional
    public ResOnlineLectureDTO createOnlineLecture(ReqCreateOnlineLectureDTO request) {
        validateDateRange(request.getValidFrom(), request.getValidTo());

        OnlineLecture onlineLecture = OnlineLecture.builder()
                .studyWeek(resolveStudyWeek(request.getStudyWeekId()))
                .grade(resolveGrade(request.getGradeId()))
                .name(request.getName())
                .overview(request.getOverview())
                .link(request.getLink())
                .validFrom(request.getValidFrom())
                .validTo(request.getValidTo())
                .build();
        return convertToDTO(onlineLectureRepository.save(onlineLecture));
    }

    @Transactional(readOnly = true)
    public List<ResOnlineLectureDTO> fetchAllOnlineLectures() {
        return onlineLectureRepository.findAll().stream().map(this::convertToDTO).toList();
    }

    @Transactional(readOnly = true)
    public ResOnlineLectureDTO fetchOnlineLectureById(UUID id) {
        OnlineLecture onlineLecture = onlineLectureRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Online lecture with id " + id + " does not exist"));
        return convertToDTO(onlineLecture);
    }

    @Transactional
    public ResOnlineLectureDTO updateOnlineLecture(UUID id, ReqUpdateOnlineLectureDTO request) {
        OnlineLecture onlineLecture = onlineLectureRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Online lecture with id " + id + " does not exist"));

        LocalDate nextValidFrom = request.getValidFrom() != null ? request.getValidFrom() : onlineLecture.getValidFrom();
        LocalDate nextValidTo = request.getValidTo() != null ? request.getValidTo() : onlineLecture.getValidTo();
        validateDateRange(nextValidFrom, nextValidTo);

        if (request.getStudyWeekId() != null) {
            onlineLecture.setStudyWeek(resolveStudyWeek(request.getStudyWeekId()));
        }
        if (request.getGradeId() != null) {
            onlineLecture.setGrade(resolveGrade(request.getGradeId()));
        }
        if (request.getName() != null) {
            onlineLecture.setName(request.getName());
        }
        if (request.getOverview() != null) {
            onlineLecture.setOverview(request.getOverview());
        }
        if (request.getLink() != null) {
            onlineLecture.setLink(request.getLink());
        }
        onlineLecture.setValidFrom(nextValidFrom);
        onlineLecture.setValidTo(nextValidTo);

        return convertToDTO(onlineLectureRepository.save(onlineLecture));
    }

    @Transactional
    public void deleteOnlineLecture(UUID id) {
        OnlineLecture onlineLecture = onlineLectureRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Online lecture with id " + id + " does not exist"));
        onlineLectureRepository.delete(onlineLecture);
    }

    @Transactional(readOnly = true)
    public List<ResOnlineLectureDTO> fetchAvailableOnlineLecturesForStudent(UUID userUuid) {
        MaterialAccessService.StudentMaterialAccess access = materialAccessService.resolveStudentMaterialAccess(userUuid);
        return onlineLectureRepository.findByGradeIdInAndValidFromLessThanEqualAndValidToGreaterThanEqualOrderByValidFromAsc(
                access.gradeIds(), access.accessEndDate(), access.accessStartDate()).stream()
                .map(this::convertToDTO)
                .toList();
    }
}
