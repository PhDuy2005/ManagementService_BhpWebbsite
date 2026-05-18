package com.DoAn1.ManagementService.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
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
import com.DoAn1.ManagementService.repository.AttendanceRepository;
import com.DoAn1.ManagementService.repository.LessonRepository;
import com.DoAn1.ManagementService.repository.RecordAttendanceRepository;
import com.DoAn1.ManagementService.repository.StudyWeekRepository;
import com.DoAn1.ManagementService.repository.TimetableTemplateRepository;
import com.DoAn1.ManagementService.util.error.IdInvalidException;

@Service
public class StudyWeekService {
    private record LessonSlot(UUID lessonTypeId, Long gradeId, LocalDate lessonDate, java.time.LocalTime lessonStartTime) {
    }

    private record DesiredLesson(TimetableTemplate template, TimetableTemplateItem item, LocalDate lessonDate) {
    }

    private final StudyWeekRepository studyWeekRepository;
    private final TimetableTemplateRepository timetableTemplateRepository;
    private final LessonRepository lessonRepository;
    private final AttendanceRepository attendanceRepository;
    private final RecordAttendanceRepository recordAttendanceRepository;

    public StudyWeekService(StudyWeekRepository studyWeekRepository,
            TimetableTemplateRepository timetableTemplateRepository,
            LessonRepository lessonRepository,
            AttendanceRepository attendanceRepository,
            RecordAttendanceRepository recordAttendanceRepository) {
        this.studyWeekRepository = studyWeekRepository;
        this.timetableTemplateRepository = timetableTemplateRepository;
        this.lessonRepository = lessonRepository;
        this.attendanceRepository = attendanceRepository;
        this.recordAttendanceRepository = recordAttendanceRepository;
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

    private Integer resolveCreateWeekNumber(Integer schoolYear, Integer requestedWeekNumber) {
        if (requestedWeekNumber != null) {
            return requestedWeekNumber;
        }

        Integer maxWeekNumber = studyWeekRepository.findMaxWeekNumberBySchoolYear(schoolYear);
        return maxWeekNumber == null ? 1 : maxWeekNumber + 1;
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

    private LessonSlot buildLessonSlot(UUID lessonTypeId, Long gradeId, LocalDate lessonDate,
            java.time.LocalTime lessonStartTime) {
        return new LessonSlot(lessonTypeId, gradeId, lessonDate, lessonStartTime);
    }

    private boolean hasLockedOperationalData(UUID lessonId) {
        return attendanceRepository.existsByLessonId(lessonId) || recordAttendanceRepository.existsByLessonId(lessonId);
    }

    private List<DesiredLesson> buildDesiredLessons(StudyWeek studyWeek) {
        List<TimetableTemplate> effectiveTemplates = timetableTemplateRepository
                .findBySchoolYearAndActiveTrueAndApplyFromLessThanEqual(studyWeek.getSchoolYear(), studyWeek.getStartDate());

        Map<Long, TimetableTemplate> latestTemplateByGrade = effectiveTemplates.stream()
                .collect(Collectors.toMap(
                        template -> template.getGrade().getId(),
                        Function.identity(),
                        (current, candidate) -> candidate.getApplyFrom().isAfter(current.getApplyFrom()) ? candidate
                                : current));

        List<DesiredLesson> desiredLessons = new ArrayList<>();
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
                        desiredLessons.add(new DesiredLesson(template, item, lessonDate));
                    }
                });
        return desiredLessons;
    }

    private void generateLessonsForStudyWeek(StudyWeek studyWeek) {
        for (DesiredLesson desiredLesson : buildDesiredLessons(studyWeek)) {
            boolean alreadyExists = lessonRepository
                    .existsByStudyWeekIdAndLessonTypeIdAndLessonDateAndLessonStartTimeAndGradeId(
                            studyWeek.getId(),
                            desiredLesson.item().getLessonType().getId(),
                            desiredLesson.lessonDate(),
                            desiredLesson.item().getStartTime(),
                            desiredLesson.template().getGrade().getId());
            if (alreadyExists) {
                continue;
            }

            lessonRepository.save(Lesson.builder()
                    .studyWeek(studyWeek)
                    .lessonType(desiredLesson.item().getLessonType())
                    .grade(desiredLesson.template().getGrade())
                    .lessonDate(desiredLesson.lessonDate())
                    .lessonStartTime(desiredLesson.item().getStartTime())
                    .realLessonLength(0)
                    .build());
        }
    }

    private void syncLessonsForUpdatedStudyWeek(StudyWeek studyWeek) {
        List<Lesson> existingLessons = lessonRepository.findByStudyWeekId(studyWeek.getId());
        Map<LessonSlot, Lesson> existingBySlot = existingLessons.stream()
                .collect(Collectors.toMap(
                        lesson -> buildLessonSlot(
                                lesson.getLessonType().getId(),
                                lesson.getGrade().getId(),
                                lesson.getLessonDate(),
                                lesson.getLessonStartTime()),
                        Function.identity(),
                        (current, ignored) -> current));

        List<DesiredLesson> desiredLessons = buildDesiredLessons(studyWeek);
        Map<LessonSlot, DesiredLesson> desiredBySlot = desiredLessons.stream()
                .collect(Collectors.toMap(
                        desiredLesson -> buildLessonSlot(
                                desiredLesson.item().getLessonType().getId(),
                                desiredLesson.template().getGrade().getId(),
                                desiredLesson.lessonDate(),
                                desiredLesson.item().getStartTime()),
                        Function.identity(),
                        (current, ignored) -> current));

        for (Map.Entry<LessonSlot, DesiredLesson> entry : desiredBySlot.entrySet()) {
            if (existingBySlot.containsKey(entry.getKey())) {
                continue;
            }

            DesiredLesson desiredLesson = entry.getValue();
            lessonRepository.save(Lesson.builder()
                    .studyWeek(studyWeek)
                    .lessonType(desiredLesson.item().getLessonType())
                    .grade(desiredLesson.template().getGrade())
                    .lessonDate(desiredLesson.lessonDate())
                    .lessonStartTime(desiredLesson.item().getStartTime())
                    .realLessonLength(0)
                    .build());
        }

        for (Map.Entry<LessonSlot, Lesson> entry : existingBySlot.entrySet()) {
            if (desiredBySlot.containsKey(entry.getKey())) {
                continue;
            }

            Lesson lesson = entry.getValue();
            if (hasLockedOperationalData(lesson.getId())) {
                continue;
            }

            lessonRepository.delete(lesson);
        }
    }

    @Transactional
    public ResStudyWeekDTO createStudyWeek(ReqCreateStudyWeekDTO request) {
        Integer nextWeekNumber = resolveCreateWeekNumber(request.getSchoolYear(), request.getWeekNumber());
        validateUniqueWeek(nextWeekNumber, request.getSchoolYear(), null);
        WeekRange weekRange = resolveWeekRange(request.getSchoolYear(), nextWeekNumber,
                request.getStartDate(), request.getEndDate());

        StudyWeek studyWeek = StudyWeek.builder()
                .weekNumber(nextWeekNumber)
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
        syncLessonsForUpdatedStudyWeek(updatedStudyWeek);
        return convertToDTO(updatedStudyWeek);
    }

    @Transactional
    public void deleteStudyWeek(UUID id) {
        StudyWeek studyWeek = studyWeekRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Study week with id " + id + " does not exist"));
        boolean hasLockedLessons = lessonRepository.findByStudyWeekId(id).stream()
                .anyMatch(lesson -> hasLockedOperationalData(lesson.getId()));
        if (hasLockedLessons) {
            throw new IllegalArgumentException(
                    "Khong the xoa study week da co lesson co attendance hoac record attendance");
        }
        lessonRepository.deleteByStudyWeekId(id);
        studyWeekRepository.delete(studyWeek);
    }
}
