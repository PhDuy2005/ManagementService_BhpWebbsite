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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateStudyWeekDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateStudyWeekDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResStudyWeekDTO;
import com.DoAn1.ManagementService.domain.table.EmployeeRATemplateItem;
import com.DoAn1.ManagementService.domain.table.Lesson;
import com.DoAn1.ManagementService.domain.table.LessonEmployeeAssignment;
import com.DoAn1.ManagementService.domain.table.StudyWeek;
import com.DoAn1.ManagementService.domain.table.TimetableTemplate;
import com.DoAn1.ManagementService.domain.table.TimetableTemplateItem;
import com.DoAn1.ManagementService.repository.AttendanceRepository;
import com.DoAn1.ManagementService.repository.LessonRepository;
import com.DoAn1.ManagementService.repository.LessonEmployeeAssignmentRepository;
import com.DoAn1.ManagementService.repository.RecordAttendanceRepository;
import com.DoAn1.ManagementService.repository.StudyWeekRepository;
import com.DoAn1.ManagementService.repository.TimetableTemplateRepository;
import com.DoAn1.ManagementService.util.error.IdInvalidException;

@Service
public class StudyWeekService {
    private static final Logger log = LoggerFactory.getLogger(StudyWeekService.class);

    private record LessonSlot(UUID lessonTypeId, Long gradeId, LocalDate lessonDate, java.time.LocalTime lessonStartTime) {
    }

    private record DesiredLesson(TimetableTemplate template, TimetableTemplateItem item, LocalDate lessonDate) {
    }

    private final StudyWeekRepository studyWeekRepository;
    private final TimetableTemplateRepository timetableTemplateRepository;
    private final LessonRepository lessonRepository;
    private final LessonEmployeeAssignmentRepository lessonEmployeeAssignmentRepository;
    private final AttendanceRepository attendanceRepository;
    private final RecordAttendanceRepository recordAttendanceRepository;
    private final EmployeeRATemplateService employeeRATemplateService;

    public StudyWeekService(StudyWeekRepository studyWeekRepository,
            TimetableTemplateRepository timetableTemplateRepository,
            LessonRepository lessonRepository,
            LessonEmployeeAssignmentRepository lessonEmployeeAssignmentRepository,
            AttendanceRepository attendanceRepository,
            RecordAttendanceRepository recordAttendanceRepository,
            EmployeeRATemplateService employeeRATemplateService) {
        this.studyWeekRepository = studyWeekRepository;
        this.timetableTemplateRepository = timetableTemplateRepository;
        this.lessonRepository = lessonRepository;
        this.lessonEmployeeAssignmentRepository = lessonEmployeeAssignmentRepository;
        this.attendanceRepository = attendanceRepository;
        this.recordAttendanceRepository = recordAttendanceRepository;
        this.employeeRATemplateService = employeeRATemplateService;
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
                        log.warn(">>> Study week uniqueness validation failed: weekNumber={}, schoolYear={}",
                                weekNumber, schoolYear);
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
        log.debug(">>> Derived default week range: schoolYear={}, weekNumber={}, startDate={}, endDate={}",
                schoolYear, weekNumber, startDate, endDate);
        return new WeekRange(startDate, endDate);
    }

    private Integer resolveCreateWeekNumber(Integer schoolYear, Integer requestedWeekNumber) {
        if (requestedWeekNumber != null) {
            log.debug(">>> Using requested week number: schoolYear={}, weekNumber={}", schoolYear, requestedWeekNumber);
            return requestedWeekNumber;
        }

        Integer maxWeekNumber = studyWeekRepository.findMaxWeekNumberBySchoolYear(schoolYear);
        Integer resolvedWeekNumber = maxWeekNumber == null ? 1 : maxWeekNumber + 1;
        log.info(">>> Auto resolved week number: schoolYear={}, maxWeekNumber={}, resolvedWeekNumber={}", schoolYear,
                maxWeekNumber, resolvedWeekNumber);
        return resolvedWeekNumber;
    }

    private WeekRange resolveWeekRange(Integer schoolYear, Integer weekNumber, LocalDate startDate, LocalDate endDate) {
        if (startDate == null && endDate == null) {
            return deriveDefaultWeekRange(schoolYear, weekNumber);
        }
        if (startDate != null && endDate == null) {
            WeekRange weekRange = new WeekRange(startDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY)),
                    startDate.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY)));
            log.debug(">>> Resolved week range from startDate only: schoolYear={}, weekNumber={}, inputStartDate={}, resolvedStartDate={}, resolvedEndDate={}",
                    schoolYear, weekNumber, startDate, weekRange.startDate(), weekRange.endDate());
            return weekRange;
        }
        if (startDate == null) {
            WeekRange weekRange = new WeekRange(endDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY)),
                    endDate.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY)));
            log.debug(">>> Resolved week range from endDate only: schoolYear={}, weekNumber={}, inputEndDate={}, resolvedStartDate={}, resolvedEndDate={}",
                    schoolYear, weekNumber, endDate, weekRange.startDate(), weekRange.endDate());
            return weekRange;
        }
        if (endDate.isBefore(startDate)) {
            log.warn(">>> Invalid study week range detected: startDate={}, endDate={}", startDate, endDate);
            throw new IllegalArgumentException("week_end_date khong duoc nho hon week_start_date");
        }
        log.debug(">>> Using explicit week range: schoolYear={}, weekNumber={}, startDate={}, endDate={}", schoolYear,
                weekNumber, startDate, endDate);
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

    private void assignEmployeesForLesson(Lesson lesson, TimetableTemplate template, TimetableTemplateItem item) {
        List<EmployeeRATemplateItem> employeeAssignments = employeeRATemplateService.findItemsForTimetableSlot(
                template.getId(), item.getLessonType().getId(), item.getDayOfWeek(), item.getStartTime());
        int createdCount = 0;
        for (EmployeeRATemplateItem employeeTemplateItem : employeeAssignments) {
            if (lessonEmployeeAssignmentRepository.existsByLessonIdAndUserId(lesson.getId(),
                    employeeTemplateItem.getUser().getId())) {
                continue;
            }
            lessonEmployeeAssignmentRepository.save(LessonEmployeeAssignment.builder()
                    .lesson(lesson)
                    .user(employeeTemplateItem.getUser())
                    .build());
            createdCount++;
        }
        if (createdCount > 0) {
            log.info(">>> Lesson employee assignments generated: lessonId={}, createdCount={}", lesson.getId(),
                    createdCount);
        }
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
        log.debug(">>> Built desired lessons for studyWeekId={}: desiredLessonCount={}", studyWeek.getId(),
                desiredLessons.size());
        return desiredLessons;
    }

    private void generateLessonsForStudyWeek(StudyWeek studyWeek) {
        int generatedCount = 0;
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

            Lesson savedLesson = lessonRepository.save(Lesson.builder()
                    .studyWeek(studyWeek)
                    .lessonType(desiredLesson.item().getLessonType())
                    .grade(desiredLesson.template().getGrade())
                    .lessonDate(desiredLesson.lessonDate())
                    .lessonStartTime(desiredLesson.item().getStartTime())
                    .realLessonLength(0)
                    .build());
            assignEmployeesForLesson(savedLesson, desiredLesson.template(), desiredLesson.item());
            generatedCount++;
        }
        log.info(">>> Lessons generated for studyWeekId={}: generatedCount={}", studyWeek.getId(), generatedCount);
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

        int createdCount = 0;
        int deletedCount = 0;
        int lockedSkippedCount = 0;

        for (Map.Entry<LessonSlot, DesiredLesson> entry : desiredBySlot.entrySet()) {
            if (existingBySlot.containsKey(entry.getKey())) {
                continue;
            }

            DesiredLesson desiredLesson = entry.getValue();
            Lesson savedLesson = lessonRepository.save(Lesson.builder()
                    .studyWeek(studyWeek)
                    .lessonType(desiredLesson.item().getLessonType())
                    .grade(desiredLesson.template().getGrade())
                    .lessonDate(desiredLesson.lessonDate())
                    .lessonStartTime(desiredLesson.item().getStartTime())
                    .realLessonLength(0)
                    .build());
            assignEmployeesForLesson(savedLesson, desiredLesson.template(), desiredLesson.item());
            createdCount++;
        }

        for (Map.Entry<LessonSlot, Lesson> entry : existingBySlot.entrySet()) {
            if (desiredBySlot.containsKey(entry.getKey())) {
                continue;
            }

            Lesson lesson = entry.getValue();
            if (hasLockedOperationalData(lesson.getId())) {
                lockedSkippedCount++;
                continue;
            }

            lessonEmployeeAssignmentRepository.deleteByLessonId(lesson.getId());
            lessonRepository.delete(lesson);
            deletedCount++;
        }
        log.info(">>> Study week lesson sync completed: studyWeekId={}, createdCount={}, deletedCount={}, lockedSkippedCount={}",
                studyWeek.getId(), createdCount, deletedCount, lockedSkippedCount);
    }

    @Transactional
    public ResStudyWeekDTO createStudyWeek(ReqCreateStudyWeekDTO request) {
        log.info(">>> Creating study week: schoolYear={}, requestedWeekNumber={}, startDate={}, endDate={}",
                request.getSchoolYear(), request.getWeekNumber(), request.getStartDate(), request.getEndDate());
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
        log.info(">>> Study week created successfully: studyWeekId={}, weekNumber={}, schoolYear={}",
                savedStudyWeek.getId(), savedStudyWeek.getWeekNumber(), savedStudyWeek.getSchoolYear());
        return convertToDTO(savedStudyWeek);
    }

    @Transactional
    public List<ResStudyWeekDTO> ensureNextTwoStudyWeeks(LocalDate currentDate) {
        log.info(">>> Ensuring next two study weeks for currentDate={}", currentDate);
        StudyWeek currentStudyWeek = studyWeekRepository
                .findFirstByStartDateLessThanEqualAndEndDateGreaterThanEqualOrderByStartDateDescWeekNumberDesc(
                        currentDate, currentDate)
                .orElse(null);
        if (currentStudyWeek == null) {
            log.warn(">>> Cannot ensure next study weeks because no current study week contains date={}", currentDate);
            return List.of();
        }

        List<ResStudyWeekDTO> createdStudyWeeks = new ArrayList<>();
        for (int offset = 1; offset <= 2; offset++) {
            Integer targetWeekNumber = currentStudyWeek.getWeekNumber() + offset;
            Integer schoolYear = currentStudyWeek.getSchoolYear();
            if (studyWeekRepository.existsByWeekNumberAndSchoolYear(targetWeekNumber, schoolYear)) {
                log.debug(">>> Study week already exists, skipping auto-create: schoolYear={}, weekNumber={}",
                        schoolYear, targetWeekNumber);
                continue;
            }

            LocalDate startDate = currentStudyWeek.getEndDate().plusDays(1).plusWeeks(offset - 1L);
            LocalDate endDate = startDate.plusDays(6);
            ResStudyWeekDTO createdStudyWeek = createStudyWeek(ReqCreateStudyWeekDTO.builder()
                    .weekNumber(targetWeekNumber)
                    .schoolYear(schoolYear)
                    .startDate(startDate)
                    .endDate(endDate)
                    .build());
            createdStudyWeeks.add(createdStudyWeek);
        }

        log.info(">>> Finished ensuring next two study weeks: currentWeekNumber={}, schoolYear={}, createdCount={}",
                currentStudyWeek.getWeekNumber(), currentStudyWeek.getSchoolYear(), createdStudyWeeks.size());
        return createdStudyWeeks;
    }

    @Transactional(readOnly = true)
    public List<ResStudyWeekDTO> fetchAllStudyWeeks() {
        log.debug(">>> Fetching all study weeks");
        return studyWeekRepository.findAll().stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResStudyWeekDTO fetchStudyWeekById(UUID id) {
        log.debug(">>> Fetching study week by id={}", id);
        StudyWeek studyWeek = studyWeekRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Study week with id " + id + " does not exist"));
        return convertToDTO(studyWeek);
    }

    @Transactional
    public ResStudyWeekDTO updateStudyWeek(UUID id, ReqUpdateStudyWeekDTO request) {
        log.info(">>> Updating study week: studyWeekId={}", id);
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
        log.info(">>> Study week updated successfully: studyWeekId={}, weekNumber={}, schoolYear={}",
                updatedStudyWeek.getId(), updatedStudyWeek.getWeekNumber(), updatedStudyWeek.getSchoolYear());
        return convertToDTO(updatedStudyWeek);
    }

    @Transactional
    public void deleteStudyWeek(UUID id) {
        log.info(">>> Deleting study week: studyWeekId={}", id);
        StudyWeek studyWeek = studyWeekRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Study week with id " + id + " does not exist"));
        boolean hasLockedLessons = lessonRepository.findByStudyWeekId(id).stream()
                .anyMatch(lesson -> hasLockedOperationalData(lesson.getId()));
        if (hasLockedLessons) {
            log.warn(">>> Delete study week rejected because locked lessons exist: studyWeekId={}", id);
            throw new IllegalArgumentException(
                    "Khong the xoa study week da co lesson co attendance hoac record attendance");
        }
        lessonEmployeeAssignmentRepository.deleteByLessonStudyWeekId(id);
        lessonRepository.deleteByStudyWeekId(id);
        studyWeekRepository.delete(studyWeek);
        log.info(">>> Study week deleted successfully: studyWeekId={}, weekNumber={}, schoolYear={}",
                studyWeek.getId(), studyWeek.getWeekNumber(), studyWeek.getSchoolYear());
    }
}
