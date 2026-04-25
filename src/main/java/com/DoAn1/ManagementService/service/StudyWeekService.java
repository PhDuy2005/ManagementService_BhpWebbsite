package com.DoAn1.ManagementService.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateStudyWeekDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateStudyWeekDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResStudyWeekDTO;
import com.DoAn1.ManagementService.domain.table.Lesson;
import com.DoAn1.ManagementService.domain.table.StudyWeek;
import com.DoAn1.ManagementService.domain.table.TimetableTemplate;
import com.DoAn1.ManagementService.domain.table.TimetableTemplateItem;
import com.DoAn1.ManagementService.repository.LessonRepository;
import com.DoAn1.ManagementService.repository.StudyWeekRepository;
import com.DoAn1.ManagementService.repository.TimetableTemplateRepository;
import com.DoAn1.ManagementService.util.error.IdInvalidException;

@Service
public class StudyWeekService {
    private final StudyWeekRepository studyWeekRepository;
    private final TimetableTemplateRepository timetableTemplateRepository;
    private final LessonRepository lessonRepository;

    public StudyWeekService(StudyWeekRepository studyWeekRepository,
            TimetableTemplateRepository timetableTemplateRepository,
            LessonRepository lessonRepository) {
        this.studyWeekRepository = studyWeekRepository;
        this.timetableTemplateRepository = timetableTemplateRepository;
        this.lessonRepository = lessonRepository;
    }

    private record WeekRange(LocalDate startDate, LocalDate endDate) {
    }

    private ResStudyWeekDTO convertToDTO(StudyWeek studyWeek) {
        if (studyWeek == null) {
            return null;
        }

        return ResStudyWeekDTO.builder()
                .id(studyWeek.getId())
                .weekNumber(studyWeek.getWeekNumber())
                .schoolYear(studyWeek.getSchoolYear())
                .startDate(studyWeek.getStartDate())
                .endDate(studyWeek.getEndDate())
                .createdAt(studyWeek.getCreatedAt())
                .updatedAt(studyWeek.getUpdatedAt())
                .createdBy(studyWeek.getCreatedBy())
                .updatedBy(studyWeek.getUpdatedBy())
                .build();
    }

    private void validateUniqueWeek(Integer weekNumber, Integer schoolYear, UUID currentId) {
        studyWeekRepository.findByWeekNumberAndSchoolYear(weekNumber, schoolYear)
                .ifPresent(existing -> {
                    if (currentId == null || !existing.getId().equals(currentId)) {
                        throw new IllegalArgumentException(
                                "Study week with weekNumber '" + weekNumber + "' and schoolYear '" + schoolYear
                                        + "' already exists");
                    }
                });
    }

    private WeekRange deriveDefaultWeekRange(Integer schoolYear, Integer weekNumber) {
        LocalDate firstDayOfYear = LocalDate.of(schoolYear, 1, 1);
        LocalDate firstSunday = firstDayOfYear.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
        LocalDate startDate = firstSunday.plusWeeks(weekNumber - 1L);
        LocalDate endDate = startDate.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY));
        return new WeekRange(startDate, endDate);
    }

    private WeekRange resolveWeekRange(Integer schoolYear, Integer weekNumber, LocalDate startDate, LocalDate endDate) {
        if (startDate == null && endDate == null) {
            return deriveDefaultWeekRange(schoolYear, weekNumber);
        }
        if (startDate != null && endDate == null) {
            return new WeekRange(startDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY)),
                    startDate.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY)));
        }
        if (startDate == null) {
            return new WeekRange(endDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY)),
                    endDate.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY)));
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("week_end_date khong duoc nho hon week_start_date");
        }
        return new WeekRange(startDate, endDate);
    }

    private LocalDate resolveLessonDate(StudyWeek studyWeek, DayOfWeek dayOfWeek) {
        LocalDate sundayAnchor = studyWeek.getStartDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        int offset = dayOfWeek == DayOfWeek.SUNDAY ? 0 : dayOfWeek.getValue();
        return sundayAnchor.plusDays(offset);
    }

    private void generateLessonsForStudyWeek(StudyWeek studyWeek) {
        List<TimetableTemplate> effectiveTemplates = timetableTemplateRepository
                .findBySchoolYearAndActiveTrueAndApplyFromLessThanEqual(studyWeek.getSchoolYear(), studyWeek.getStartDate());

        Map<Long, TimetableTemplate> latestTemplateByGrade = effectiveTemplates.stream()
                .collect(Collectors.toMap(
                        template -> template.getGrade().getId(),
                        Function.identity(),
                        (current, candidate) -> candidate.getApplyFrom().isAfter(current.getApplyFrom()) ? candidate
                                : current));

        latestTemplateByGrade.values().stream()
                .sorted(Comparator.comparing(template -> template.getGrade().getId()))
                .forEach(template -> {
                    List<TimetableTemplateItem> items = template.getItems() == null ? List.of() : template.getItems().stream()
                            .sorted(Comparator.comparing(TimetableTemplateItem::getSortOrder)
                                    .thenComparing(TimetableTemplateItem::getStartTime))
                            .toList();

                    for (TimetableTemplateItem item : items) {
                        LocalDate lessonDate = resolveLessonDate(studyWeek, item.getDayOfWeek());
                        if (lessonDate.isBefore(studyWeek.getStartDate()) || lessonDate.isAfter(studyWeek.getEndDate())) {
                            continue;
                        }

                        boolean alreadyExists = lessonRepository
                                .existsByStudyWeekIdAndLessonTypeIdAndLessonDateAndLessonStartTimeAndGradeId(
                                        studyWeek.getId(),
                                        item.getLessonType().getId(),
                                        lessonDate,
                                        item.getStartTime(),
                                        template.getGrade().getId());
                        if (alreadyExists) {
                            continue;
                        }

                        lessonRepository.save(Lesson.builder()
                                .studyWeek(studyWeek)
                                .lessonType(item.getLessonType())
                                .grade(template.getGrade())
                                .lessonDate(lessonDate)
                                .lessonStartTime(item.getStartTime())
                                .realLessonLength(item.getLessonType().getLessonTime())
                                .build());
                    }
                });
    }

    @Transactional
    public ResStudyWeekDTO createStudyWeek(ReqCreateStudyWeekDTO request) {
        validateUniqueWeek(request.getWeekNumber(), request.getSchoolYear(), null);
        WeekRange weekRange = resolveWeekRange(request.getSchoolYear(), request.getWeekNumber(),
                request.getStartDate(), request.getEndDate());

        StudyWeek studyWeek = StudyWeek.builder()
                .weekNumber(request.getWeekNumber())
                .schoolYear(request.getSchoolYear())
                .startDate(weekRange.startDate())
                .endDate(weekRange.endDate())
                .build();

        StudyWeek savedStudyWeek = studyWeekRepository.save(studyWeek);
        generateLessonsForStudyWeek(savedStudyWeek);
        return convertToDTO(savedStudyWeek);
    }

    @Transactional(readOnly = true)
    public List<ResStudyWeekDTO> fetchAllStudyWeeks() {
        return studyWeekRepository.findAll().stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResStudyWeekDTO fetchStudyWeekById(UUID id) {
        StudyWeek studyWeek = studyWeekRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Study week with id " + id + " does not exist"));
        return convertToDTO(studyWeek);
    }

    @Transactional
    public ResStudyWeekDTO updateStudyWeek(UUID id, ReqUpdateStudyWeekDTO request) {
        StudyWeek studyWeek = studyWeekRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Study week with id " + id + " does not exist"));

        Integer nextWeekNumber = request.getWeekNumber() != null ? request.getWeekNumber() : studyWeek.getWeekNumber();
        Integer nextSchoolYear = request.getSchoolYear() != null ? request.getSchoolYear() : studyWeek.getSchoolYear();
        validateUniqueWeek(nextWeekNumber, nextSchoolYear, id);

        LocalDate candidateStartDate = request.getStartDate() != null ? request.getStartDate() : studyWeek.getStartDate();
        LocalDate candidateEndDate = request.getEndDate() != null ? request.getEndDate() : studyWeek.getEndDate();
        WeekRange weekRange = resolveWeekRange(nextSchoolYear, nextWeekNumber,
                candidateStartDate, candidateEndDate);

        studyWeek.setWeekNumber(nextWeekNumber);
        studyWeek.setSchoolYear(nextSchoolYear);
        studyWeek.setStartDate(weekRange.startDate());
        studyWeek.setEndDate(weekRange.endDate());

        StudyWeek updatedStudyWeek = studyWeekRepository.save(studyWeek);
        lessonRepository.deleteByStudyWeekId(updatedStudyWeek.getId());
        generateLessonsForStudyWeek(updatedStudyWeek);
        return convertToDTO(updatedStudyWeek);
    }

    @Transactional
    public void deleteStudyWeek(UUID id) {
        StudyWeek studyWeek = studyWeekRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Study week with id " + id + " does not exist"));
        lessonRepository.deleteByStudyWeekId(id);
        studyWeekRepository.delete(studyWeek);
    }
}
