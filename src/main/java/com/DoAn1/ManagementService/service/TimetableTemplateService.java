package com.DoAn1.ManagementService.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateTimetableTemplateDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqTimetableTemplateItemDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateTimetableTemplateDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResGradeDTO;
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
import com.DoAn1.ManagementService.util.error.IdInvalidException;

@Service
public class TimetableTemplateService {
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
        return gradeRepository.findById(gradeId)
                .orElseThrow(() -> new IdInvalidException("Grade with id " + gradeId + " does not exist"));
    }

    private List<TimetableTemplateItem> buildItems(TimetableTemplate timetableTemplate,
            List<ReqTimetableTemplateItemDTO> items) {
        if (items == null || items.isEmpty()) {
            return new ArrayList<>();
        }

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
        TimetableTemplate template = TimetableTemplate.builder()
                .name(request.getName())
                .grade(resolveGrade(request.getGradeId()))
                .schoolYear(request.getSchoolYear())
                .applyFrom(request.getApplyFrom())
                .active(request.getActive())
                .build();
        template.setItems(buildItems(template, request.getItems()));
        return convertToDTO(timetableTemplateRepository.save(template));
    }

    @Transactional(readOnly = true)
    public List<ResTimetableTemplateDTO> fetchAllTimetableTemplates() {
        return timetableTemplateRepository.findAll().stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResTimetableTemplateDTO fetchTimetableTemplateById(UUID id) {
        TimetableTemplate template = timetableTemplateRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Timetable template with id " + id + " does not exist"));
        return convertToDTO(template);
    }

    public TimetableTemplate getTimetableTemplateEntity(UUID id) {
        return timetableTemplateRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Timetable template with id " + id + " does not exist"));
    }

    @Transactional
    public ResTimetableTemplateDTO updateTimetableTemplate(UUID id, ReqUpdateTimetableTemplateDTO request) {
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
            template.getItems().clear();
            template.getItems().addAll(buildItems(template, request.getItems()));
        }

        return convertToDTO(timetableTemplateRepository.save(template));
    }

    @Transactional
    public void deleteTimetableTemplate(UUID id) {
        TimetableTemplate template = timetableTemplateRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Timetable template with id " + id + " does not exist"));
        if (periodRepository.countByTimetableTemplateId(id) > 0) {
            throw new IllegalArgumentException("Khong the xoa timetable template da duoc gan cho period");
        }
        timetableTemplateRepository.delete(template);
    }
}
