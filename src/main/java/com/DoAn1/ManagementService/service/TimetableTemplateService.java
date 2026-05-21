package com.DoAn1.ManagementService.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateTimetableTemplateDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqTimetableTemplateItemDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateTimetableTemplateDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResGradeDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResLoginDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResStudentTimetableTemplateDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResTimetableTemplateDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResTimetableTemplateItemDTO;
import com.DoAn1.ManagementService.domain.table.Grade;
import com.DoAn1.ManagementService.domain.table.LessonType;
import com.DoAn1.ManagementService.domain.table.TimetableTemplate;
import com.DoAn1.ManagementService.domain.table.TimetableTemplateItem;
import com.DoAn1.ManagementService.repository.GradeRepository;
import com.DoAn1.ManagementService.repository.LessonTypeRepository;
import com.DoAn1.ManagementService.repository.PeriodRepository;
import com.DoAn1.ManagementService.repository.TimetableTemplateRepository;
import com.DoAn1.ManagementService.util.SecurityUtil;
import com.DoAn1.ManagementService.util.error.IdInvalidException;

@Service
public class TimetableTemplateService {
    private static final Logger log = LoggerFactory.getLogger(TimetableTemplateService.class);
    private final TimetableTemplateRepository timetableTemplateRepository;
    private final GradeRepository gradeRepository;
    private final LessonTypeRepository lessonTypeRepository;
    private final PeriodRepository periodRepository;

    public TimetableTemplateService(TimetableTemplateRepository timetableTemplateRepository,
            GradeRepository gradeRepository, LessonTypeRepository lessonTypeRepository, PeriodRepository periodRepository) {
        this.timetableTemplateRepository = timetableTemplateRepository;
        this.gradeRepository = gradeRepository;
        this.lessonTypeRepository = lessonTypeRepository;
        this.periodRepository = periodRepository;
    }

    private Grade resolveGrade(Long gradeId) {
        log.debug(">>> Resolving grade for timetable template: gradeId={}", gradeId);
        return gradeRepository.findById(gradeId)
                .orElseThrow(() -> new IdInvalidException("Grade with id " + gradeId + " does not exist"));
    }

    private List<TimetableTemplateItem> buildItems(TimetableTemplate timetableTemplate,
            List<ReqTimetableTemplateItemDTO> items) {
        if (items == null || items.isEmpty()) {
            log.debug(">>> No timetable template items provided for templateId={}", timetableTemplate.getId());
            return new ArrayList<>();
        }

        log.debug(">>> Building timetable template items: templateId={}, itemCount={}", timetableTemplate.getId(),
                items.size());
        List<TimetableTemplateItem> results = new ArrayList<>();
        for (ReqTimetableTemplateItemDTO item : items) {
            LessonType lessonType = lessonTypeRepository.findById(item.getLessonTypeId())
                    .orElseThrow(() -> new IdInvalidException(
                            "Lesson type with id " + item.getLessonTypeId() + " does not exist"));
            results.add(TimetableTemplateItem.builder()
                    .timetableTemplate(timetableTemplate)
                    .lessonType(lessonType)
                    .dayOfWeek(item.getDayOfWeek())
                    .startTime(item.getStartTime())
                    .sortOrder(item.getSortOrder())
                    .build());
        }
        return results;
    }

    private ResTimetableTemplateItemDTO convertItemToDTO(TimetableTemplateItem item) {
        return ResTimetableTemplateItemDTO.builder()
                .id(item.getId())
                .lessonTypeId(item.getLessonType().getId())
                .lessonTypeName(item.getLessonType().getName())
                .dayOfWeek(item.getDayOfWeek())
                .startTime(item.getStartTime())
                .sortOrder(item.getSortOrder())
                .build();
    }

    private ResTimetableTemplateDTO convertToDTO(TimetableTemplate template) {
        return ResTimetableTemplateDTO.builder()
                .id(template.getId())
                .name(template.getName())
                .grade(ResGradeDTO.builder()
                        .id(template.getGrade().getId())
                        .name(template.getGrade().getName())
                        .build())
                .schoolYear(template.getSchoolYear())
                .applyFrom(template.getApplyFrom())
                .active(template.getActive())
                .items(template.getItems() == null ? List.of() : template.getItems().stream()
                        .sorted(Comparator.comparing(TimetableTemplateItem::getSortOrder))
                        .map(this::convertItemToDTO)
                        .toList())
                .createdAt(template.getCreatedAt())
                .updatedAt(template.getUpdatedAt())
                .createdBy(template.getCreatedBy())
                .updatedBy(template.getUpdatedBy())
                .build();
    }

    @Transactional
    public ResTimetableTemplateDTO createTimetableTemplate(ReqCreateTimetableTemplateDTO request) {
        log.info(">>> Creating timetable template: name={}, gradeId={}, schoolYear={}, active={}", request.getName(),
                request.getGradeId(), request.getSchoolYear(), request.getActive());
        TimetableTemplate template = TimetableTemplate.builder()
                .name(request.getName())
                .grade(resolveGrade(request.getGradeId()))
                .schoolYear(request.getSchoolYear())
                .applyFrom(request.getApplyFrom())
                .active(request.getActive())
                .build();
        template.setItems(buildItems(template, request.getItems()));
        TimetableTemplate savedTemplate = timetableTemplateRepository.save(template);
        log.info(">>> Timetable template created successfully: id={}, name={}", savedTemplate.getId(),
                savedTemplate.getName());
        return convertToDTO(savedTemplate);
    }

    @Transactional(readOnly = true)
    public List<ResTimetableTemplateDTO> fetchAllTimetableTemplates() {
        log.debug(">>> Fetching all timetable templates");
        return timetableTemplateRepository.findAll().stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResTimetableTemplateDTO fetchTimetableTemplateById(UUID id) {
        log.debug(">>> Fetching timetable template by id: id={}", id);
        TimetableTemplate template = timetableTemplateRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Timetable template with id " + id + " does not exist"));
        return convertToDTO(template);
    }

    public TimetableTemplate getTimetableTemplateEntity(UUID id) {
        log.debug(">>> Fetching timetable template entity by id: id={}", id);
        return timetableTemplateRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Timetable template with id " + id + " does not exist"));
    }

    @Transactional(readOnly = true)
    public ResTimetableTemplateDTO fetchCurrentTimetableTemplateByGradeId(Long gradeId) {
        log.debug(">>> Fetching current timetable template by gradeId: gradeId={}", gradeId);
        resolveGrade(gradeId);
        TimetableTemplate template = timetableTemplateRepository
                .findFirstByGradeIdAndActiveTrueAndApplyFromLessThanEqualOrderByApplyFromDescSchoolYearDesc(
                        gradeId, LocalDate.now())
                .orElseThrow(() -> new IdInvalidException(
                        "Khong tim thay timetable template hien hanh cho gradeId " + gradeId));
        return convertToDTO(template);
    }

    @Transactional(readOnly = true)
    public ResTimetableTemplateDTO fetchCurrentTimetableTemplateByGradeName(String gradeName) {
        log.debug(">>> Fetching current timetable template by gradeName: gradeName={}", gradeName);
        gradeRepository.findByName(gradeName)
                .orElseThrow(() -> new IdInvalidException("Grade with name " + gradeName + " does not exist"));

        TimetableTemplate template = timetableTemplateRepository
                .findFirstByGradeNameIgnoreCaseAndActiveTrueAndApplyFromLessThanEqualOrderByApplyFromDescSchoolYearDesc(
                        gradeName, LocalDate.now())
                .orElseThrow(() -> new IdInvalidException(
                        "Khong tim thay timetable template hien hanh cho gradeName " + gradeName));
        return convertToDTO(template);
    }

    @Transactional(readOnly = true)
    public List<ResStudentTimetableTemplateDTO> fetchCurrentTimetableTemplatesForCurrentStudent() {
        List<ResLoginDTO.GradeAccess> currentStudentGrades = SecurityUtil.getCurrentUserGradeAccessesFromToken();
        log.debug(">>> Fetching current timetable templates for current student: gradeCount={}",
                currentStudentGrades.size());

        return currentStudentGrades.stream()
                .sorted(Comparator.comparing(ResLoginDTO.GradeAccess::getGradeId))
                .map(gradeAccess -> ResStudentTimetableTemplateDTO.builder()
                        .gradeId(gradeAccess.getGradeId())
                        .gradeName(gradeAccess.getGradeName())
                        .expiredDate(gradeAccess.getExpiredDate())
                        .timetableTemplate(timetableTemplateRepository
                                .findFirstByGradeIdAndActiveTrueAndApplyFromLessThanEqualOrderByApplyFromDescSchoolYearDesc(
                                        gradeAccess.getGradeId(), LocalDate.now())
                                .map(this::convertToDTO)
                                .orElse(null))
                        .build())
                .toList();
    }

    @Transactional
    public ResTimetableTemplateDTO updateTimetableTemplate(UUID id, ReqUpdateTimetableTemplateDTO request) {
        log.info(">>> Updating timetable template: id={}", id);
        TimetableTemplate template = timetableTemplateRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Timetable template with id " + id + " does not exist"));

        if (request.getName() != null) {
            template.setName(request.getName());
        }
        if (request.getGradeId() != null) {
            template.setGrade(resolveGrade(request.getGradeId()));
        }
        if (request.getSchoolYear() != null) {
            template.setSchoolYear(request.getSchoolYear());
        }
        if (request.getApplyFrom() != null) {
            template.setApplyFrom(request.getApplyFrom());
        }
        if (request.getActive() != null) {
            template.setActive(request.getActive());
        }
        if (request.getItems() != null) {
            log.debug(">>> Replacing timetable template items: id={}, itemCount={}", id, request.getItems().size());
            template.getItems().clear();
            template.getItems().addAll(buildItems(template, request.getItems()));
        }

        TimetableTemplate savedTemplate = timetableTemplateRepository.save(template);
        log.info(">>> Timetable template updated successfully: id={}, name={}", savedTemplate.getId(),
                savedTemplate.getName());
        return convertToDTO(savedTemplate);
    }

    @Transactional
    public void deleteTimetableTemplate(UUID id) {
        log.info(">>> Deleting timetable template: id={}", id);
        TimetableTemplate template = timetableTemplateRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Timetable template with id " + id + " does not exist"));
        if (periodRepository.countByTimetableTemplateId(id) > 0) {
            log.warn(">>> Delete timetable template rejected because it is already assigned to period: id={}", id);
            throw new IllegalArgumentException("Khong the xoa timetable template da duoc gan cho period");
        }
        timetableTemplateRepository.delete(template);
        log.info(">>> Timetable template deleted successfully: id={}", id);
    }
}
