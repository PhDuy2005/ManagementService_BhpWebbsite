package com.DoAn1.ManagementService.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateAttendanceDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqBulkCreateAttendanceDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateAttendanceDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResAttendanceDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResBulkAttendanceDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResLessonAttendanceCandidateDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResAttendanceWeeklyLessonGroupedDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResAttendanceWeeklySummaryDTO;
import com.DoAn1.ManagementService.domain.table.Attendance;
import com.DoAn1.ManagementService.domain.table.Lesson;
import com.DoAn1.ManagementService.domain.table.LessonType;
import com.DoAn1.ManagementService.domain.table.Period;
import com.DoAn1.ManagementService.domain.table.PeriodSettingLessonType;
import com.DoAn1.ManagementService.domain.table.Student;
import com.DoAn1.ManagementService.domain.table.StudyWeek;
import com.DoAn1.ManagementService.domain.table.TimetableTemplateItem;
import com.DoAn1.ManagementService.repository.AttendanceRepository;
import com.DoAn1.ManagementService.repository.LessonRepository;
import com.DoAn1.ManagementService.repository.PeriodRepository;
import com.DoAn1.ManagementService.repository.StudentRepository;
import com.DoAn1.ManagementService.repository.StudyWeekRepository;
import com.DoAn1.ManagementService.util.error.IdInvalidException;

@Service
public class AttendanceService {
    private static final Logger log = LoggerFactory.getLogger(AttendanceService.class);
    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final LessonRepository lessonRepository;
    private final PeriodRepository periodRepository;
    private final StudyWeekRepository studyWeekRepository;

    public AttendanceService(AttendanceRepository attendanceRepository, StudentRepository studentRepository,
            LessonRepository lessonRepository, PeriodRepository periodRepository, StudyWeekRepository studyWeekRepository) {
        this.attendanceRepository = attendanceRepository;
        this.studentRepository = studentRepository;
        this.lessonRepository = lessonRepository;
        this.periodRepository = periodRepository;
        this.studyWeekRepository = studyWeekRepository;
    }

    private Student resolveStudent(UUID userUuid) {
        log.debug(">>> Resolving student for attendance: userUuid={}", userUuid);
        return studentRepository.findById(userUuid)
                .orElseThrow(() -> new IdInvalidException("Student with user_uuid " + userUuid + " does not exist"));
    }

    private Lesson resolveLesson(UUID lessonUuid) {
        log.debug(">>> Resolving lesson for attendance: lessonUuid={}", lessonUuid);
        return lessonRepository.findById(lessonUuid)
                .orElseThrow(() -> new IdInvalidException("Lesson with id " + lessonUuid + " does not exist"));
    }

    private void validateUniqueAttendance(UUID attendanceId, UUID studentId, UUID lessonId) {
        attendanceRepository.findByStudentIdAndLessonId(studentId, lessonId)
                .ifPresent(existingAttendance -> {
                    if (attendanceId == null || !existingAttendance.getId().equals(attendanceId)) {
                        log.warn(">>> Attendance uniqueness validation failed: existingAttendanceId={}, studentId={}, lessonId={}",
                                existingAttendance.getId(), studentId, lessonId);
                        throw new IllegalArgumentException("Hoc sinh da duoc diem danh cho lesson nay");
                    }
                });
    }

    private List<Period> resolveApplicablePeriods(Student student, Lesson lesson) {
        Integer schoolYear = lesson.getStudyWeek().getSchoolYear();
        Integer weekNumber = lesson.getStudyWeek().getWeekNumber();

        List<Period> applicablePeriods = periodRepository.findByStudentIdAndSchoolYear(student.getId(), schoolYear).stream()
                .filter(period -> period.getGrade().getId().equals(lesson.getGrade().getId()))
                .filter(period -> weekNumber >= period.getPeriodStartWeek()
                        && weekNumber < period.getPeriodStartWeek() + period.getNumberOfWeek())
                .filter(period -> isLessonTypeAllowedForPeriod(period, lesson.getLessonType()))
                .toList();
        log.debug(">>> Resolved applicable periods for attendance: studentId={}, lessonId={}, periodCount={}",
                student.getId(), lesson.getId(), applicablePeriods.size());
        return applicablePeriods;
    }

    private boolean isLessonTypeAllowedForPeriod(Period period, LessonType lessonType) {
        if (period.getPeriodSetting() != null && period.getPeriodSetting().getLessonTypeConfigs() != null
                && !period.getPeriodSetting().getLessonTypeConfigs().isEmpty()) {
            return period.getPeriodSetting().getLessonTypeConfigs().stream()
                    .map(PeriodSettingLessonType::getLessonType)
                    .map(LessonType::getId)
                    .anyMatch(lessonType.getId()::equals);
        }
        if (period.getTimetableTemplate() != null && period.getTimetableTemplate().getItems() != null) {
            return period.getTimetableTemplate().getItems().stream()
                    .map(TimetableTemplateItem::getLessonType)
                    .map(LessonType::getId)
                    .anyMatch(lessonType.getId()::equals);
        }
        return false;
    }

    private void validateAttendanceBusiness(Student student, Lesson lesson) {
        if (resolveApplicablePeriods(student, lesson).isEmpty()) {
            log.warn(">>> Attendance business validation failed because no applicable period was found: studentId={}, lessonId={}",
                    student.getId(), lesson.getId());
            throw new IllegalArgumentException(
                    "Hoc sinh khong co period hop le cho lesson nay trong study week tuong ung");
        }
    }

    private ResAttendanceDTO.PreviousAttendanceInfo resolvePreviousAttendanceInfo(Attendance attendance) {
        List<Attendance> previousAttendances = attendanceRepository.findPreviousAttendancesInSameWeekAndLessonType(
                attendance.getStudent().getId(),
                attendance.getLesson().getStudyWeek().getId(),
                attendance.getLesson().getLessonType().getId(),
                attendance.getLesson().getLessonDate(),
                attendance.getLesson().getLessonStartTime(),
                attendance.getId(),
                PageRequest.of(0, 1));
        if (previousAttendances.isEmpty()) {
            return null;
        }

        Attendance previousAttendance = previousAttendances.get(0);
        return ResAttendanceDTO.PreviousAttendanceInfo.builder()
                .attendanceUuid(previousAttendance.getId())
                .lessonUuid(previousAttendance.getLesson().getId())
                .attendanceTime(previousAttendance.getAttendanceTime())
                .lessonDate(previousAttendance.getLesson().getLessonDate())
                .lessonStartTime(previousAttendance.getLesson().getLessonStartTime())
                .build();
    }

    private ResAttendanceDTO convertToDTO(Attendance attendance) {
        return ResAttendanceDTO.builder()
                .id(attendance.getId())
                .attendanceTime(attendance.getAttendanceTime())
                .student(ResAttendanceDTO.StudentInfo.builder()
                        .userUuid(attendance.getStudent().getId())
                        .studentId(attendance.getStudent().getStudentId())
                        .fullName(attendance.getStudent().getUser().getFullName())
                        .build())
                .lesson(ResAttendanceDTO.LessonInfo.builder()
                        .lessonUuid(attendance.getLesson().getId())
                        .weekUuid(attendance.getLesson().getStudyWeek().getId())
                        .weekNumber(attendance.getLesson().getStudyWeek().getWeekNumber())
                        .schoolYear(attendance.getLesson().getStudyWeek().getSchoolYear())
                        .lessonTypeUuid(attendance.getLesson().getLessonType().getId())
                        .lessonTypeName(attendance.getLesson().getLessonType().getName())
                        .lessonDate(attendance.getLesson().getLessonDate())
                        .lessonStartTime(attendance.getLesson().getLessonStartTime())
                        .build())
                .previousAttendance(resolvePreviousAttendanceInfo(attendance))
                .createdAt(attendance.getCreatedAt())
                .updatedAt(attendance.getUpdatedAt())
                .createdBy(attendance.getCreatedBy())
                .updatedBy(attendance.getUpdatedBy())
                .build();
    }

    private ResAttendanceDTO.PreviousAttendanceInfo resolvePreviousAttendanceInfoForStudentAndLesson(Student student,
            Lesson lesson) {
        List<Attendance> previousAttendances = attendanceRepository.findPreviousAttendancesInSameWeekAndLessonType(
                student.getId(),
                lesson.getStudyWeek().getId(),
                lesson.getLessonType().getId(),
                lesson.getLessonDate(),
                lesson.getLessonStartTime(),
                null,
                PageRequest.of(0, 1));
        if (previousAttendances.isEmpty()) {
            return null;
        }
        Attendance previousAttendance = previousAttendances.get(0);
        return ResAttendanceDTO.PreviousAttendanceInfo.builder()
                .attendanceUuid(previousAttendance.getId())
                .lessonUuid(previousAttendance.getLesson().getId())
                .attendanceTime(previousAttendance.getAttendanceTime())
                .lessonDate(previousAttendance.getLesson().getLessonDate())
                .lessonStartTime(previousAttendance.getLesson().getLessonStartTime())
                .build();
    }

    private Attendance createAttendanceEntity(Student student, Lesson lesson, LocalDateTime attendanceTime) {
        validateUniqueAttendance(null, student.getId(), lesson.getId());
        validateAttendanceBusiness(student, lesson);

        return Attendance.builder()
                .student(student)
                .lesson(lesson)
                .attendanceTime(attendanceTime != null ? attendanceTime : LocalDateTime.now())
                .build();
    }

    private List<String> parseStudentIds(String studentIdsRaw) {
        if (studentIdsRaw == null || studentIdsRaw.isBlank()) {
            return List.of();
        }
        return studentIdsRaw.lines()
                .flatMap(line -> java.util.Arrays.stream(line.split("[,;\\s]+")))
                .map(String::trim)
                .filter(item -> !item.isBlank())
                .collect(Collectors.collectingAndThen(
                        Collectors.toCollection(LinkedHashSet::new),
                        ArrayList::new));
    }

    private Map<UUID, LessonType> resolveRequiredLessonTypesForWeek(Student student, Integer schoolYear, Integer weekNumber) {
        List<Period> activePeriods = periodRepository.findByStudentIdAndSchoolYear(student.getId(), schoolYear).stream()
                .filter(period -> weekNumber >= period.getPeriodStartWeek()
                        && weekNumber < period.getPeriodStartWeek() + period.getNumberOfWeek())
                .toList();

        Map<UUID, LessonType> requiredLessonTypes = new LinkedHashMap<>();
        for (Period period : activePeriods) {
            if (period.getPeriodSetting() != null && period.getPeriodSetting().getLessonTypeConfigs() != null
                    && !period.getPeriodSetting().getLessonTypeConfigs().isEmpty()) {
                for (PeriodSettingLessonType config : period.getPeriodSetting().getLessonTypeConfigs()) {
                    requiredLessonTypes.putIfAbsent(config.getLessonType().getId(), config.getLessonType());
                }
                continue;
            }
            if (period.getTimetableTemplate() != null && period.getTimetableTemplate().getItems() != null) {
                for (TimetableTemplateItem item : period.getTimetableTemplate().getItems()) {
                    requiredLessonTypes.putIfAbsent(item.getLessonType().getId(), item.getLessonType());
                }
            }
        }

        log.debug(">>> Resolved required lesson types for week: studentId={}, schoolYear={}, weekNumber={}, lessonTypeCount={}",
                student.getId(), schoolYear, weekNumber, requiredLessonTypes.size());
        return requiredLessonTypes;
    }

    private ResAttendanceWeeklySummaryDTO buildWeeklySummary(Student student, StudyWeek studyWeek,
            List<Attendance> schoolYearAttendances) {
        Map<UUID, LessonType> requiredLessonTypes = resolveRequiredLessonTypesForWeek(student, studyWeek.getSchoolYear(),
                studyWeek.getWeekNumber());

        List<Attendance> weekAttendances = schoolYearAttendances.stream()
                .filter(attendance -> attendance.getLesson().getStudyWeek().getId().equals(studyWeek.getId()))
                .sorted(Comparator.comparing((Attendance attendance) -> attendance.getLesson().getLessonDate())
                        .thenComparing(attendance -> attendance.getLesson().getLessonStartTime()))
                .toList();

        List<ResAttendanceWeeklySummaryDTO.LessonTypeSummary> lessonTypeSummaries = new ArrayList<>();
        int attendedLessonTypes = 0;

        for (LessonType lessonType : requiredLessonTypes.values()) {
            List<Attendance> matchedAttendances = weekAttendances.stream()
                    .filter(attendance -> attendance.getLesson().getLessonType().getId().equals(lessonType.getId()))
                    .toList();

            boolean attended = !matchedAttendances.isEmpty();
            if (attended) {
                attendedLessonTypes++;
            }

            lessonTypeSummaries.add(ResAttendanceWeeklySummaryDTO.LessonTypeSummary.builder()
                    .lessonTypeUuid(lessonType.getId())
                    .lessonTypeName(lessonType.getName())
                    .requiredMinimum(1)
                    .attendanceCount(matchedAttendances.size())
                    .attended(attended)
                    .attendanceRecords(matchedAttendances.stream()
                            .map(attendance -> ResAttendanceWeeklySummaryDTO.AttendanceRecord.builder()
                                    .attendanceUuid(attendance.getId())
                                    .lessonUuid(attendance.getLesson().getId())
                                    .attendanceTime(attendance.getAttendanceTime())
                                    .lessonDate(attendance.getLesson().getLessonDate())
                                    .lessonStartTime(attendance.getLesson().getLessonStartTime())
                                    .build())
                            .toList())
                    .build());
        }

        return ResAttendanceWeeklySummaryDTO.builder()
                .userUuid(student.getId())
                .studentId(student.getStudentId())
                .fullName(student.getUser().getFullName())
                .weekUuid(studyWeek.getId())
                .weekNumber(studyWeek.getWeekNumber())
                .schoolYear(studyWeek.getSchoolYear())
                .weekStartDate(studyWeek.getStartDate())
                .weekEndDate(studyWeek.getEndDate())
                .totalRequiredLessonTypes(requiredLessonTypes.size())
                .attendedLessonTypes(attendedLessonTypes)
                .absentLessonTypes(requiredLessonTypes.size() - attendedLessonTypes)
                .lessonTypeSummaries(lessonTypeSummaries)
                .build();
    }

    private List<StudyWeek> resolveStudyWeeksForSummary(Student student, Integer schoolYear, Integer fromWeekNumber,
            Integer toWeekNumber) {
        if (fromWeekNumber != null && toWeekNumber != null && fromWeekNumber > toWeekNumber) {
            log.warn(">>> Weekly attendance summary range validation failed: studentId={}, schoolYear={}, fromWeekNumber={}, toWeekNumber={}",
                    student.getId(), schoolYear, fromWeekNumber, toWeekNumber);
            throw new IllegalArgumentException("fromWeekNumber khong duoc lon hon toWeekNumber");
        }

        List<StudyWeek> studyWeeks = studyWeekRepository.findAll().stream()
                .filter(studyWeek -> studyWeek.getSchoolYear().equals(schoolYear))
                .filter(studyWeek -> fromWeekNumber == null || studyWeek.getWeekNumber() >= fromWeekNumber)
                .filter(studyWeek -> toWeekNumber == null || studyWeek.getWeekNumber() <= toWeekNumber)
                .filter(studyWeek -> !resolveRequiredLessonTypesForWeek(student, schoolYear, studyWeek.getWeekNumber()).isEmpty())
                .sorted(Comparator.comparing(StudyWeek::getWeekNumber))
                .toList();
        log.debug(">>> Resolved study weeks for attendance summary: studentId={}, schoolYear={}, fromWeekNumber={}, toWeekNumber={}, studyWeekCount={}",
                student.getId(), schoolYear, fromWeekNumber, toWeekNumber, studyWeeks.size());
        return studyWeeks;
    }

    @Transactional
    public ResAttendanceDTO createAttendance(ReqCreateAttendanceDTO request) {
        log.info(">>> Creating attendance: userUuid={}, lessonUuid={}", request.getUserUuid(), request.getLessonUuid());
        Student student = resolveStudent(request.getUserUuid());
        Lesson lesson = resolveLesson(request.getLessonUuid());
        Attendance attendance = createAttendanceEntity(student, lesson, request.getAttendanceTime());

        Attendance savedAttendance = attendanceRepository.save(attendance);
        log.info(">>> Attendance created successfully: id={}, studentId={}, lessonId={}", savedAttendance.getId(),
                savedAttendance.getStudent().getId(), savedAttendance.getLesson().getId());
        return convertToDTO(savedAttendance);
    }

    @Transactional(readOnly = true)
    public List<ResAttendanceDTO> fetchAllAttendances() {
        log.debug(">>> Fetching all attendances");
        return attendanceRepository.findAll().stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResAttendanceDTO fetchAttendanceById(UUID id) {
        log.debug(">>> Fetching attendance by id: id={}", id);
        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Attendance with id " + id + " does not exist"));
        return convertToDTO(attendance);
    }

    @Transactional
    public ResAttendanceDTO updateAttendance(UUID id, ReqUpdateAttendanceDTO request) {
        log.info(">>> Updating attendance: id={}", id);
        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Attendance with id " + id + " does not exist"));

        Student student = request.getUserUuid() != null ? resolveStudent(request.getUserUuid()) : attendance.getStudent();
        Lesson lesson = request.getLessonUuid() != null ? resolveLesson(request.getLessonUuid()) : attendance.getLesson();
        LocalDateTime attendanceTime = request.getAttendanceTime() != null ? request.getAttendanceTime()
                : attendance.getAttendanceTime();

        validateUniqueAttendance(id, student.getId(), lesson.getId());
        validateAttendanceBusiness(student, lesson);

        attendance.setStudent(student);
        attendance.setLesson(lesson);
        attendance.setAttendanceTime(attendanceTime);

        Attendance savedAttendance = attendanceRepository.save(attendance);
        log.info(">>> Attendance updated successfully: id={}, studentId={}, lessonId={}", savedAttendance.getId(),
                savedAttendance.getStudent().getId(), savedAttendance.getLesson().getId());
        return convertToDTO(savedAttendance);
    }

    @Transactional
    public void deleteAttendance(UUID id) {
        log.info(">>> Deleting attendance: id={}", id);
        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Attendance with id " + id + " does not exist"));
        attendanceRepository.delete(attendance);
        log.info(">>> Attendance deleted successfully: id={}", id);
    }

    @Transactional
    public ResBulkAttendanceDTO createBulkAttendance(ReqBulkCreateAttendanceDTO request) {
        log.info(">>> Creating bulk attendance: lessonUuid={}", request.getLessonUuid());
        Lesson lesson = resolveLesson(request.getLessonUuid());
        List<String> requestedStudentIds = parseStudentIds(request.getStudentIds());
        if (requestedStudentIds.isEmpty()) {
            throw new IllegalArgumentException("studentIds khong duoc de trong");
        }

        Map<String, Student> studentMap = studentRepository
                .findByStudentIdInAndSchoolYear(requestedStudentIds, lesson.getStudyWeek().getSchoolYear()).stream()
                .collect(Collectors.toMap(Student::getStudentId, student -> student, (first, second) -> first));

        List<ResAttendanceDTO> successes = new ArrayList<>();
        List<ResBulkAttendanceDTO.FailureItem> failures = new ArrayList<>();

        for (String studentId : requestedStudentIds) {
            Student student = studentMap.get(studentId);
            if (student == null) {
                failures.add(ResBulkAttendanceDTO.FailureItem.builder()
                        .studentId(studentId)
                        .message("Student with student_id " + studentId + " and schoolYear "
                                + lesson.getStudyWeek().getSchoolYear() + " does not exist")
                        .build());
                continue;
            }

            try {
                Attendance attendance = createAttendanceEntity(student, lesson, request.getAttendanceTime());
                Attendance savedAttendance = attendanceRepository.save(attendance);
                successes.add(convertToDTO(savedAttendance));
            } catch (RuntimeException ex) {
                failures.add(ResBulkAttendanceDTO.FailureItem.builder()
                        .studentId(studentId)
                        .message(ex.getMessage())
                        .build());
            }
        }

        log.info(">>> Bulk attendance completed: lessonUuid={}, successCount={}, failureCount={}", lesson.getId(),
                successes.size(), failures.size());
        return ResBulkAttendanceDTO.builder()
                .lessonUuid(lesson.getId())
                .schoolYear(lesson.getStudyWeek().getSchoolYear())
                .weekNumber(lesson.getStudyWeek().getWeekNumber())
                .requestedStudentIds(requestedStudentIds)
                .successCount(successes.size())
                .failureCount(failures.size())
                .successes(successes)
                .failures(failures)
                .build();
    }

    @Transactional(readOnly = true)
    public List<ResAttendanceWeeklySummaryDTO> fetchWeeklyAttendanceSummary(UUID userUuid, Integer schoolYear,
            Integer weekNumber) {
        log.info(">>> Fetching weekly attendance summary for student: userUuid={}, schoolYear={}, weekNumber={}",
                userUuid, schoolYear, weekNumber);
        Student student = resolveStudent(userUuid);
        List<Attendance> schoolYearAttendances = attendanceRepository.findByStudentIdAndLessonStudyWeekSchoolYear(userUuid,
                schoolYear);
        List<StudyWeek> studyWeeks = resolveStudyWeeksForSummary(student, schoolYear, weekNumber, weekNumber);

        return studyWeeks.stream()
                .map(studyWeek -> buildWeeklySummary(student, studyWeek, schoolYearAttendances))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ResAttendanceWeeklySummaryDTO> fetchWeeklyAttendanceSummaryByRange(UUID userUuid, Integer schoolYear,
            Integer fromWeekNumber, Integer toWeekNumber) {
        log.info(">>> Fetching weekly attendance summary by range for student: userUuid={}, schoolYear={}, fromWeekNumber={}, toWeekNumber={}",
                userUuid, schoolYear, fromWeekNumber, toWeekNumber);
        Student student = resolveStudent(userUuid);
        List<Attendance> schoolYearAttendances = attendanceRepository.findByStudentIdAndLessonStudyWeekSchoolYear(userUuid,
                schoolYear);
        List<StudyWeek> studyWeeks = resolveStudyWeeksForSummary(student, schoolYear, fromWeekNumber, toWeekNumber);

        return studyWeeks.stream()
                .map(studyWeek -> buildWeeklySummary(student, studyWeek, schoolYearAttendances))
                .toList();
    }

    private List<Student> resolveStudentsForWeeklySummary(Long gradeId) {
        List<Student> students = studentRepository.findAll().stream()
                .filter(student -> gradeId == null
                        || (student.getGrades() != null
                                && student.getGrades().stream().anyMatch(grade -> grade.getId().equals(gradeId))))
                .sorted(Comparator.comparing((Student student) -> student.getStudentId() == null ? "" : student.getStudentId())
                        .thenComparing(student -> student.getUser().getFullName()))
                .toList();
        log.debug(">>> Resolved students for weekly attendance summary: gradeId={}, studentCount={}", gradeId,
                students.size());
        return students;
    }

    private StudyWeek resolveStudyWeek(Integer schoolYear, Integer weekNumber) {
        log.debug(">>> Resolving study week for attendance export: schoolYear={}, weekNumber={}", schoolYear,
                weekNumber);
        return studyWeekRepository.findByWeekNumberAndSchoolYear(weekNumber, schoolYear)
                .orElseThrow(() -> new IdInvalidException(
                        "Study week with weekNumber " + weekNumber + " and schoolYear " + schoolYear
                                + " does not exist"));
    }

    private Cell createCell(Row row, int columnIndex, String value, CellStyle style) {
        Cell cell = row.createCell(columnIndex);
        cell.setCellValue(value);
        if (style != null) {
            cell.setCellStyle(style);
        }
        return cell;
    }

    private CellStyle buildInfoLabelStyle(XSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        return style;
    }

    private CellStyle buildTitleStyle(XSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 14);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.LEFT);
        return style;
    }

    private CellStyle buildHeaderStyle(XSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private CellStyle buildBodyStyle(XSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    @Transactional(readOnly = true)
    public List<ResAttendanceWeeklySummaryDTO> fetchWeeklySummaryForAllStudents(Integer schoolYear,
            Integer weekNumber, Long gradeId) {
        log.info(">>> Fetching weekly attendance summary for all students: schoolYear={}, weekNumber={}, gradeId={}",
                schoolYear, weekNumber, gradeId);
        StudyWeek studyWeek = studyWeekRepository.findByWeekNumberAndSchoolYear(weekNumber, schoolYear)
                .orElseThrow(() -> new IdInvalidException(
                        "Study week with weekNumber " + weekNumber + " and schoolYear " + schoolYear
                                + " does not exist"));

        List<Attendance> schoolYearAttendances = attendanceRepository.findByLessonStudyWeekSchoolYear(schoolYear);

        return resolveStudentsForWeeklySummary(gradeId).stream()
                .map(student -> buildWeeklySummary(student, studyWeek, schoolYearAttendances))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ResLessonAttendanceCandidateDTO> fetchAttendanceCandidatesByLesson(UUID lessonUuid) {
        log.info(">>> Fetching attendance candidates by lesson: lessonUuid={}", lessonUuid);
        Lesson lesson = resolveLesson(lessonUuid);
        Integer schoolYear = lesson.getStudyWeek().getSchoolYear();
        Integer weekNumber = lesson.getStudyWeek().getWeekNumber();

        List<Student> students = studentRepository.findAll().stream()
                .filter(student -> student.getGrades() != null
                        && student.getGrades().stream().anyMatch(grade -> grade.getId().equals(lesson.getGrade().getId())))
                .sorted(Comparator.comparing((Student student) -> student.getStudentId() == null ? "" : student.getStudentId())
                        .thenComparing(student -> student.getUser().getFullName()))
                .toList();

        List<ResLessonAttendanceCandidateDTO> candidates = new ArrayList<>();
        for (Student student : students) {
            List<Period> applicablePeriods = resolveApplicablePeriods(student, lesson).stream()
                    .filter(period -> period.getSchoolYear().equals(schoolYear))
                    .filter(period -> period.getWeekLeft() != null && period.getWeekLeft() > 0)
                    .toList();
            if (applicablePeriods.isEmpty()) {
                continue;
            }

            Integer weekLeft = applicablePeriods.stream()
                    .map(Period::getWeekLeft)
                    .max(Integer::compareTo)
                    .orElse(0);

            candidates.add(ResLessonAttendanceCandidateDTO.builder()
                    .userUuid(student.getId())
                    .studentId(student.getStudentId())
                    .fullName(student.getUser().getFullName())
                    .weekLeft(weekLeft)
                    .previousAttendance(resolvePreviousAttendanceInfoForStudentAndLesson(student, lesson))
                    .build());
        }

        log.info(">>> Attendance candidates fetched successfully: lessonUuid={}, candidateCount={}, schoolYear={}, weekNumber={}",
                lessonUuid, candidates.size(), schoolYear, weekNumber);
        return candidates;
    }

    @Transactional(readOnly = true)
    public List<ResAttendanceWeeklySummaryDTO> fetchWeeklyAbsentOnlySummaryForAllStudents(Integer schoolYear,
            Integer weekNumber, Long gradeId) {
        log.info(">>> Fetching weekly absent-only attendance summary for all students: schoolYear={}, weekNumber={}, gradeId={}",
                schoolYear, weekNumber, gradeId);
        return fetchWeeklySummaryForAllStudents(schoolYear, weekNumber, gradeId).stream()
                .filter(summary -> summary.getAbsentLessonTypes() != null && summary.getAbsentLessonTypes() > 0)
                .toList();
    }

    @Transactional(readOnly = true)
    public byte[] exportWeeklyAbsentOnlySummaryForAllStudentsAsExcel(Integer schoolYear, Integer weekNumber,
            Long gradeId) {
        log.info(">>> Exporting weekly absent-only attendance summary to Excel: schoolYear={}, weekNumber={}, gradeId={}",
                schoolYear, weekNumber, gradeId);
        StudyWeek studyWeek = resolveStudyWeek(schoolYear, weekNumber);
        List<ResAttendanceWeeklySummaryDTO> summaries = fetchWeeklyAbsentOnlySummaryForAllStudents(schoolYear,
                weekNumber, gradeId);

        Map<String, String> lessonTypeColumns = summaries.stream()
                .flatMap(summary -> summary.getLessonTypeSummaries().stream())
                .sorted(Comparator.comparing(ResAttendanceWeeklySummaryDTO.LessonTypeSummary::getLessonTypeName))
                .collect(Collectors.toMap(
                        ResAttendanceWeeklySummaryDTO.LessonTypeSummary::getLessonTypeName,
                        ResAttendanceWeeklySummaryDTO.LessonTypeSummary::getLessonTypeName,
                        (first, second) -> first,
                        LinkedHashMap::new));

        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            XSSFSheet sheet = workbook.createSheet("Absent Weekly Summary");
            CellStyle titleStyle = buildTitleStyle(workbook);
            CellStyle infoLabelStyle = buildInfoLabelStyle(workbook);
            CellStyle headerStyle = buildHeaderStyle(workbook);
            CellStyle bodyStyle = buildBodyStyle(workbook);

            createCell(sheet.createRow(0), 0, "BÁO CÁO HỌC SINH VẮNG THEO TUẦN", titleStyle);

            Row row2 = sheet.createRow(1);
            createCell(row2, 0, "Năm học", infoLabelStyle);
            createCell(row2, 1, String.valueOf(schoolYear), null);

            Row row3 = sheet.createRow(2);
            createCell(row3, 0, "Tuần", infoLabelStyle);
            createCell(row3, 1, String.valueOf(weekNumber), null);

            Row row4 = sheet.createRow(3);
            createCell(row4, 0, "Ngày bắt đầu", infoLabelStyle);
            createCell(row4, 1, String.valueOf(studyWeek.getStartDate()), null);

            Row row5 = sheet.createRow(4);
            createCell(row5, 0, "Ngày kết thúc", infoLabelStyle);
            createCell(row5, 1, String.valueOf(studyWeek.getEndDate()), null);

            Row row6 = sheet.createRow(5);
            createCell(row6, 0, "Ngày xuất báo cáo", infoLabelStyle);
            createCell(row6, 1, String.valueOf(LocalDate.now()), null);
            if (gradeId != null) {
                createCell(row6, 2, "Grade ID", infoLabelStyle);
                createCell(row6, 3, String.valueOf(gradeId), null);
            }

            Row headerRow = sheet.createRow(7);
            int columnIndex = 0;
            createCell(headerRow, columnIndex++, "Họ và tên", headerStyle);
            createCell(headerRow, columnIndex++, "Student ID", headerStyle);
            for (String lessonTypeName : lessonTypeColumns.keySet()) {
                createCell(headerRow, columnIndex++, lessonTypeName, headerStyle);
            }
            createCell(headerRow, columnIndex++, "Tổng loại ca bắt buộc", headerStyle);
            createCell(headerRow, columnIndex++, "Số loại ca đã học", headerStyle);
            createCell(headerRow, columnIndex, "Số loại ca vắng", headerStyle);

            int rowIndex = 8;
            for (ResAttendanceWeeklySummaryDTO summary : summaries) {
                Row row = sheet.createRow(rowIndex++);
                int currentColumn = 0;
                createCell(row, currentColumn++, summary.getFullName(), bodyStyle);
                createCell(row, currentColumn++, summary.getStudentId() == null ? "" : summary.getStudentId(), bodyStyle);

                Map<String, ResAttendanceWeeklySummaryDTO.LessonTypeSummary> summaryByLessonType = summary
                        .getLessonTypeSummaries().stream()
                        .collect(Collectors.toMap(
                                ResAttendanceWeeklySummaryDTO.LessonTypeSummary::getLessonTypeName,
                                item -> item,
                                (first, second) -> first,
                                LinkedHashMap::new));

                for (String lessonTypeName : lessonTypeColumns.keySet()) {
                    ResAttendanceWeeklySummaryDTO.LessonTypeSummary lessonTypeSummary = summaryByLessonType
                            .get(lessonTypeName);
                    String cellValue = lessonTypeSummary == null ? ""
                            : Boolean.TRUE.equals(lessonTypeSummary.getAttended()) ? "Đã học" : "Vắng";
                    createCell(row, currentColumn++, cellValue, bodyStyle);
                }

                createCell(row, currentColumn++, String.valueOf(summary.getTotalRequiredLessonTypes()), bodyStyle);
                createCell(row, currentColumn++, String.valueOf(summary.getAttendedLessonTypes()), bodyStyle);
                createCell(row, currentColumn, String.valueOf(summary.getAbsentLessonTypes()), bodyStyle);
            }

            for (int i = 0; i <= lessonTypeColumns.size() + 4; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(outputStream);
            log.info(">>> Weekly absent-only attendance summary Excel exported successfully: schoolYear={}, weekNumber={}, gradeId={}, rowCount={}",
                    schoolYear, weekNumber, gradeId, summaries.size());
            return outputStream.toByteArray();
        } catch (IOException e) {
            log.error(">>> Failed to export weekly absent-only attendance summary Excel: schoolYear={}, weekNumber={}, gradeId={}",
                    schoolYear, weekNumber, gradeId, e);
            throw new IllegalStateException("Khong the xuat file Excel bao cao hoc sinh vang theo tuan", e);
        }
    }

    @Transactional(readOnly = true)
    public ResAttendanceWeeklyLessonGroupedDTO fetchWeeklyLessonGroupedSummary(Integer schoolYear, Integer weekNumber,
            Long gradeId) {
        log.info(">>> Fetching weekly lesson-grouped attendance summary: schoolYear={}, weekNumber={}, gradeId={}",
                schoolYear, weekNumber, gradeId);
        StudyWeek studyWeek = studyWeekRepository.findByWeekNumberAndSchoolYear(weekNumber, schoolYear)
                .orElseThrow(() -> new IdInvalidException(
                        "Study week with weekNumber " + weekNumber + " and schoolYear " + schoolYear
                                + " does not exist"));

        List<Lesson> lessons = lessonRepository.findByStudyWeekId(studyWeek.getId()).stream()
                .filter(lesson -> gradeId == null || lesson.getGrade().getId().equals(gradeId))
                .sorted(Comparator.comparing((Lesson lesson) -> lesson.getLessonType().getName())
                        .thenComparing(Lesson::getLessonDate)
                        .thenComparing(Lesson::getLessonStartTime))
                .toList();

        Map<UUID, List<Lesson>> lessonsByLessonType = lessons.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        lesson -> lesson.getLessonType().getId(),
                        LinkedHashMap::new,
                        java.util.stream.Collectors.toList()));

        List<ResAttendanceWeeklyLessonGroupedDTO.LessonTypeGroup> lessonTypeGroups = lessonsByLessonType.values().stream()
                .map(groupedLessons -> ResAttendanceWeeklyLessonGroupedDTO.LessonTypeGroup.builder()
                        .lessonTypeUuid(groupedLessons.get(0).getLessonType().getId())
                        .lessonTypeName(groupedLessons.get(0).getLessonType().getName())
                        .lessons(groupedLessons.stream()
                                .map(lesson -> ResAttendanceWeeklyLessonGroupedDTO.LessonItem.builder()
                                        .lessonUuid(lesson.getId())
                                        .lessonDate(lesson.getLessonDate())
                                        .lessonStartTime(lesson.getLessonStartTime())
                                        .studentAttendanceCount(attendanceRepository.countByLessonId(lesson.getId()))
                                        .build())
                                .toList())
                        .build())
                .toList();

        return ResAttendanceWeeklyLessonGroupedDTO.builder()
                .weekUuid(studyWeek.getId())
                .weekNumber(studyWeek.getWeekNumber())
                .schoolYear(studyWeek.getSchoolYear())
                .lessonTypeGroups(lessonTypeGroups)
                .build();
    }
}
