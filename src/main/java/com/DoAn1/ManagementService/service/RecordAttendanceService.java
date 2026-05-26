package com.DoAn1.ManagementService.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateRecordAttendanceDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateRecordAttendanceDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResRecordAttendanceDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResRecordAttendanceWeeklySummaryDTO;
import com.DoAn1.ManagementService.domain.table.Lesson;
import com.DoAn1.ManagementService.domain.table.RecordAttendance;
import com.DoAn1.ManagementService.domain.table.StudyWeek;
import com.DoAn1.ManagementService.domain.table.User;
import com.DoAn1.ManagementService.repository.LessonRepository;
import com.DoAn1.ManagementService.repository.RecordAttendanceRepository;
import com.DoAn1.ManagementService.repository.StudyWeekRepository;
import com.DoAn1.ManagementService.repository.UserRepository;
import com.DoAn1.ManagementService.util.error.IdInvalidException;

@Service
public class RecordAttendanceService {
    private static final String STUDENT_ROLE_NAME = "STUDENT";
    private static final Logger log = LoggerFactory.getLogger(RecordAttendanceService.class);

    private final RecordAttendanceRepository recordAttendanceRepository;
    private final UserRepository userRepository;
    private final LessonRepository lessonRepository;
    private final StudyWeekRepository studyWeekRepository;

    public RecordAttendanceService(RecordAttendanceRepository recordAttendanceRepository, UserRepository userRepository,
            LessonRepository lessonRepository, StudyWeekRepository studyWeekRepository) {
        this.recordAttendanceRepository = recordAttendanceRepository;
        this.userRepository = userRepository;
        this.lessonRepository = lessonRepository;
        this.studyWeekRepository = studyWeekRepository;
    }

    private User resolveUser(UUID userUuid) {
        log.debug(">>> Resolving user for record attendance: userUuid={}", userUuid);
        return userRepository.findById(userUuid)
                .orElseThrow(() -> new IdInvalidException("User with user_uuid " + userUuid + " does not exist"));
    }

    private Lesson resolveLesson(UUID lessonUuid) {
        log.debug(">>> Resolving lesson for record attendance: lessonUuid={}", lessonUuid);
        return lessonRepository.findById(lessonUuid)
                .orElseThrow(() -> new IdInvalidException("Lesson with id " + lessonUuid + " does not exist"));
    }

    private void validateNonStudentUser(User user) {
        if (user.getRole() == null) {
            log.warn(">>> Record attendance validation failed because user has no role: userUuid={}", user.getId());
            throw new IllegalArgumentException("User chua co role, khong the ghi record attendance");
        }
        if (STUDENT_ROLE_NAME.equalsIgnoreCase(user.getRole().getName())) {
            log.warn(">>> Record attendance validation failed because user is student: userUuid={}", user.getId());
            throw new IllegalArgumentException("Record attendance khong ap dung cho student");
        }
    }

    private void validateUniqueRecordAttendance(UUID recordAttendanceId, UUID userId, UUID lessonId) {
        recordAttendanceRepository.findByUserIdAndLessonId(userId, lessonId)
                .ifPresent(existingRecord -> {
                    if (recordAttendanceId == null || !existingRecord.getId().equals(recordAttendanceId)) {
                        log.warn(">>> Record attendance uniqueness validation failed: existingRecordAttendanceId={}, userId={}, lessonId={}",
                                existingRecord.getId(), userId, lessonId);
                        throw new IllegalArgumentException("Nhan su da co record attendance cho lesson nay");
                    }
                });
    }

    private Integer resolveLessonTimeForCreate(ReqCreateRecordAttendanceDTO request, Lesson lesson) {
        if (request.getLessonTime() != null) {
            return request.getLessonTime();
        }
        Integer defaultLessonTime = lesson.getRealLessonLength() == null ? 0 : lesson.getRealLessonLength();
        log.debug(">>> Defaulting record attendance lessonTime from lesson.realLessonLength: lessonUuid={}, lessonTime={}",
                lesson.getId(), defaultLessonTime);
        return defaultLessonTime;
    }

    private Integer resolveLessonTimeForUpdate(ReqUpdateRecordAttendanceDTO request, Lesson requestedLesson,
            RecordAttendance existingRecordAttendance) {
        if (request.getLessonTime() != null) {
            return request.getLessonTime();
        }
        boolean lessonChanged = request.getLessonUuid() != null
                && !requestedLesson.getId().equals(existingRecordAttendance.getLesson().getId());
        if (lessonChanged) {
            Integer defaultLessonTime = requestedLesson.getRealLessonLength() == null ? 0
                    : requestedLesson.getRealLessonLength();
            log.debug(">>> Defaulting updated record attendance lessonTime from new lesson.realLessonLength: lessonUuid={}, lessonTime={}",
                    requestedLesson.getId(), defaultLessonTime);
            return defaultLessonTime;
        }
        return existingRecordAttendance.getLessonTime();
    }

    private List<User> resolveNonStudentUsers() {
        List<User> users = userRepository.findAll().stream()
                .filter(user -> user.getRole() != null)
                .filter(user -> !STUDENT_ROLE_NAME.equalsIgnoreCase(user.getRole().getName()))
                .toList();
        log.debug(">>> Resolved non-student users for record attendance summary: userCount={}", users.size());
        return users;
    }

    private ResRecordAttendanceDTO convertToDTO(RecordAttendance recordAttendance) {
        return ResRecordAttendanceDTO.builder()
                .id(recordAttendance.getId())
                .user(ResRecordAttendanceDTO.UserInfo.builder()
                        .userUuid(recordAttendance.getUser().getId())
                        .fullName(recordAttendance.getUser().getFullName())
                        .email(recordAttendance.getUser().getEmail())
                        .roleName(recordAttendance.getUser().getRole() == null ? null
                                : recordAttendance.getUser().getRole().getName())
                        .build())
                .recordAttendanceTime(recordAttendance.getRecordAttendanceTime())
                .lesson(ResRecordAttendanceDTO.LessonInfo.builder()
                        .lessonUuid(recordAttendance.getLesson().getId())
                        .weekUuid(recordAttendance.getLesson().getStudyWeek().getId())
                        .weekNumber(recordAttendance.getLesson().getStudyWeek().getWeekNumber())
                        .schoolYear(recordAttendance.getLesson().getStudyWeek().getSchoolYear())
                        .lessonTypeUuid(recordAttendance.getLesson().getLessonType().getId())
                        .lessonTypeName(recordAttendance.getLesson().getLessonType().getName())
                        .lessonDate(recordAttendance.getLesson().getLessonDate())
                        .lessonStartTime(recordAttendance.getLesson().getLessonStartTime())
                        .build())
                .lessonTime(recordAttendance.getLessonTime())
                .overtime(recordAttendance.getOvertime())
                .createdAt(recordAttendance.getCreatedAt())
                .updatedAt(recordAttendance.getUpdatedAt())
                .createdBy(recordAttendance.getCreatedBy())
                .updatedBy(recordAttendance.getUpdatedBy())
                .build();
    }

    private ResRecordAttendanceWeeklySummaryDTO buildWeeklySummary(User user, Integer schoolYear, Integer weekNumber,
            List<RecordAttendance> schoolYearRecords) {
        List<RecordAttendance> weekRecords = schoolYearRecords.stream()
                .filter(recordAttendance -> recordAttendance.getUser().getId().equals(user.getId()))
                .filter(recordAttendance -> recordAttendance.getLesson().getStudyWeek().getWeekNumber().equals(weekNumber))
                .sorted(Comparator.comparing((RecordAttendance item) -> item.getLesson().getLessonDate())
                        .thenComparing(item -> item.getLesson().getLessonStartTime()))
                .toList();

        UUID weekUuid = weekRecords.isEmpty() ? null : weekRecords.get(0).getLesson().getStudyWeek().getId();
        Map<UUID, List<RecordAttendance>> groupedByLessonType = weekRecords.stream()
                .collect(Collectors.groupingBy(item -> item.getLesson().getLessonType().getId(),
                        java.util.LinkedHashMap::new, Collectors.toList()));

        List<ResRecordAttendanceWeeklySummaryDTO.LessonTypeSummary> lessonTypeSummaries = new ArrayList<>();
        for (List<RecordAttendance> lessonTypeRecords : groupedByLessonType.values()) {
            RecordAttendance firstRecord = lessonTypeRecords.get(0);
            int totalLessonTime = lessonTypeRecords.stream().mapToInt(RecordAttendance::getLessonTime).sum();
            int totalOvertime = lessonTypeRecords.stream().mapToInt(RecordAttendance::getOvertime).sum();

            lessonTypeSummaries.add(ResRecordAttendanceWeeklySummaryDTO.LessonTypeSummary.builder()
                    .lessonTypeUuid(firstRecord.getLesson().getLessonType().getId())
                    .lessonTypeName(firstRecord.getLesson().getLessonType().getName())
                    .recordCount(lessonTypeRecords.size())
                    .totalLessonTime(totalLessonTime)
                    .totalOvertime(totalOvertime)
                    .records(lessonTypeRecords.stream().map(this::convertToDTO).toList())
                    .build());
        }

        return ResRecordAttendanceWeeklySummaryDTO.builder()
                .userUuid(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .roleName(user.getRole() == null ? null : user.getRole().getName())
                .weekUuid(weekUuid)
                .weekNumber(weekNumber)
                .schoolYear(schoolYear)
                .lessonTypeSummaries(lessonTypeSummaries)
                .totalRecords(weekRecords.size())
                .totalLessonTime(weekRecords.stream().mapToInt(RecordAttendance::getLessonTime).sum())
                .totalOvertime(weekRecords.stream().mapToInt(RecordAttendance::getOvertime).sum())
                .build();
    }

    private StudyWeek resolveStudyWeek(Integer schoolYear, Integer weekNumber) {
        log.debug(">>> Resolving study week for record attendance export: schoolYear={}, weekNumber={}", schoolYear,
                weekNumber);
        return studyWeekRepository.findByWeekNumberAndSchoolYear(weekNumber, schoolYear)
                .orElseThrow(() -> new IdInvalidException(
                        "Study week with weekNumber " + weekNumber + " and schoolYear " + schoolYear
                                + " does not exist"));
    }

    private String formatHoursFromMinutes(Integer minutes) {
        if (minutes == null) {
            return "0";
        }
        double hours = minutes / 60.0;
        if (Math.floor(hours) == hours) {
            return Long.toString((long) hours);
        }
        String text = String.format(java.util.Locale.US, "%.2f", hours);
        if (text.contains(".")) {
            text = text.replaceAll("0+$", "").replaceAll("\\.$", "");
        }
        return text;
    }

    private int roundMinutesToQuarterHour(Integer minutes) {
        if (minutes == null) {
            return 0;
        }
        if (minutes >= 0) {
            return (int) (Math.ceil(minutes / 15.0) * 15);
        }
        return (int) (Math.ceil(minutes / 15.0) * 15);
    }

    private int sumRoundedLessonMinutes(List<ResRecordAttendanceDTO> records) {
        return records.stream()
                .map(ResRecordAttendanceDTO::getLessonTime)
                .mapToInt(this::roundMinutesToQuarterHour)
                .sum();
    }

    private int sumRoundedOvertimeMinutes(List<ResRecordAttendanceDTO> records) {
        return records.stream()
                .map(ResRecordAttendanceDTO::getOvertime)
                .mapToInt(this::roundMinutesToQuarterHour)
                .sum();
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
    public byte[] exportWeeklySummaryForAllNonStudentsAsExcel(Integer schoolYear, Integer weekNumber) {
        log.info(">>> Exporting record attendance weekly summary to Excel: schoolYear={}, weekNumber={}", schoolYear,
                weekNumber);
        StudyWeek studyWeek = resolveStudyWeek(schoolYear, weekNumber);
        List<ResRecordAttendanceWeeklySummaryDTO> summaries = fetchWeeklySummaryForAllNonStudents(schoolYear, weekNumber);

        Map<String, String> lessonTypeColumns = summaries.stream()
                .flatMap(summary -> summary.getLessonTypeSummaries().stream())
                .sorted(Comparator.comparing(ResRecordAttendanceWeeklySummaryDTO.LessonTypeSummary::getLessonTypeName))
                .collect(Collectors.toMap(
                        ResRecordAttendanceWeeklySummaryDTO.LessonTypeSummary::getLessonTypeName,
                        ResRecordAttendanceWeeklySummaryDTO.LessonTypeSummary::getLessonTypeName,
                        (first, second) -> first,
                        LinkedHashMap::new));

        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            XSSFSheet sheet = workbook.createSheet("Weekly Summary");
            CellStyle titleStyle = buildTitleStyle(workbook);
            CellStyle infoLabelStyle = buildInfoLabelStyle(workbook);
            CellStyle headerStyle = buildHeaderStyle(workbook);
            CellStyle bodyStyle = buildBodyStyle(workbook);

            createCell(sheet.createRow(0), 0, "BÁO CÁO CHẤM CÔNG THEO TUẦN", titleStyle);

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

            Row headerRow = sheet.createRow(7);
            int columnIndex = 0;
            createCell(headerRow, columnIndex++, "Họ và tên", headerStyle);
            for (String lessonTypeName : lessonTypeColumns.keySet()) {
                createCell(headerRow, columnIndex++, lessonTypeName, headerStyle);
            }
            createCell(headerRow, columnIndex++, "Tổng giờ làm", headerStyle);
            createCell(headerRow, columnIndex++, "Tổng số ca có chấm công", headerStyle);
            createCell(headerRow, columnIndex, "Tổng giờ OT", headerStyle);

            int rowIndex = 8;
            for (ResRecordAttendanceWeeklySummaryDTO summary : summaries) {
                Row row = sheet.createRow(rowIndex++);
                int currentColumn = 0;
                createCell(row, currentColumn++, summary.getFullName(), bodyStyle);

                Map<String, ResRecordAttendanceWeeklySummaryDTO.LessonTypeSummary> summaryByLessonType = summary
                        .getLessonTypeSummaries().stream()
                        .collect(Collectors.toMap(
                                ResRecordAttendanceWeeklySummaryDTO.LessonTypeSummary::getLessonTypeName,
                                item -> item,
                                (first, second) -> first,
                                LinkedHashMap::new));

                for (String lessonTypeName : lessonTypeColumns.keySet()) {
                    ResRecordAttendanceWeeklySummaryDTO.LessonTypeSummary lessonTypeSummary = summaryByLessonType
                            .get(lessonTypeName);
                    String cellValue = lessonTypeSummary == null ? "0|0"
                            : formatHoursFromMinutes(sumRoundedLessonMinutes(lessonTypeSummary.getRecords())) + "|"
                                    + formatHoursFromMinutes(sumRoundedOvertimeMinutes(lessonTypeSummary.getRecords()));
                    createCell(row, currentColumn++, cellValue, bodyStyle);
                }

                List<ResRecordAttendanceDTO> allRecords = summary.getLessonTypeSummaries().stream()
                        .flatMap(item -> item.getRecords().stream())
                        .toList();
                int totalRoundedLessonMinutes = sumRoundedLessonMinutes(allRecords);
                int totalRoundedOvertimeMinutes = sumRoundedOvertimeMinutes(allRecords);
                createCell(row, currentColumn++, formatHoursFromMinutes(totalRoundedLessonMinutes), bodyStyle);
                createCell(row, currentColumn++, String.valueOf(summary.getTotalRecords()), bodyStyle);
                createCell(row, currentColumn, formatHoursFromMinutes(totalRoundedOvertimeMinutes), bodyStyle);
            }

            for (int i = 0; i <= lessonTypeColumns.size() + 3; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(outputStream);
            log.info(">>> Record attendance weekly summary Excel exported successfully: schoolYear={}, weekNumber={}, userCount={}",
                    schoolYear, weekNumber, summaries.size());
            return outputStream.toByteArray();
        } catch (IOException e) {
            log.error(">>> Failed to export record attendance weekly summary Excel: schoolYear={}, weekNumber={}",
                    schoolYear, weekNumber, e);
            throw new IllegalStateException("Khong the xuat file Excel bao cao cham cong theo tuan", e);
        }
    }

    @Transactional
    public ResRecordAttendanceDTO createRecordAttendance(ReqCreateRecordAttendanceDTO request) {
        log.info(">>> Creating record attendance: userUuid={}, lessonUuid={}", request.getUserUuid(),
                request.getLessonUuid());
        User user = resolveUser(request.getUserUuid());
        Lesson lesson = resolveLesson(request.getLessonUuid());
        validateNonStudentUser(user);
        validateUniqueRecordAttendance(null, user.getId(), lesson.getId());

        RecordAttendance recordAttendance = RecordAttendance.builder()
                .user(user)
                .lesson(lesson)
                .recordAttendanceTime(
                        request.getRecordAttendanceTime() != null ? request.getRecordAttendanceTime() : LocalDateTime.now())
                .lessonTime(resolveLessonTimeForCreate(request, lesson))
                .overtime(request.getOvertime())
                .build();

        RecordAttendance savedRecordAttendance = recordAttendanceRepository.save(recordAttendance);
        log.info(">>> Record attendance created successfully: id={}, userUuid={}, lessonUuid={}",
                savedRecordAttendance.getId(), savedRecordAttendance.getUser().getId(),
                savedRecordAttendance.getLesson().getId());
        return convertToDTO(savedRecordAttendance);
    }

    @Transactional(readOnly = true)
    public List<ResRecordAttendanceDTO> fetchAllRecordAttendances() {
        log.debug(">>> Fetching all record attendances");
        return recordAttendanceRepository.findAll().stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResRecordAttendanceDTO fetchRecordAttendanceById(UUID id) {
        log.debug(">>> Fetching record attendance by id: id={}", id);
        RecordAttendance recordAttendance = recordAttendanceRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Record attendance with id " + id + " does not exist"));
        return convertToDTO(recordAttendance);
    }

    @Transactional
    public ResRecordAttendanceDTO updateRecordAttendance(UUID id, ReqUpdateRecordAttendanceDTO request) {
        log.info(">>> Updating record attendance: id={}", id);
        RecordAttendance recordAttendance = recordAttendanceRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Record attendance with id " + id + " does not exist"));

        User user = request.getUserUuid() != null ? resolveUser(request.getUserUuid()) : recordAttendance.getUser();
        Lesson lesson = request.getLessonUuid() != null ? resolveLesson(request.getLessonUuid()) : recordAttendance.getLesson();
        LocalDateTime recordAttendanceTime = request.getRecordAttendanceTime() != null ? request.getRecordAttendanceTime()
                : recordAttendance.getRecordAttendanceTime();
        Integer lessonTime = resolveLessonTimeForUpdate(request, lesson, recordAttendance);
        Integer overtime = request.getOvertime() != null ? request.getOvertime() : recordAttendance.getOvertime();

        validateNonStudentUser(user);
        validateUniqueRecordAttendance(id, user.getId(), lesson.getId());

        recordAttendance.setUser(user);
        recordAttendance.setLesson(lesson);
        recordAttendance.setRecordAttendanceTime(recordAttendanceTime);
        recordAttendance.setLessonTime(lessonTime);
        recordAttendance.setOvertime(overtime);

        RecordAttendance savedRecordAttendance = recordAttendanceRepository.save(recordAttendance);
        log.info(">>> Record attendance updated successfully: id={}, userUuid={}, lessonUuid={}",
                savedRecordAttendance.getId(), savedRecordAttendance.getUser().getId(),
                savedRecordAttendance.getLesson().getId());
        return convertToDTO(savedRecordAttendance);
    }

    @Transactional
    public void deleteRecordAttendance(UUID id) {
        log.info(">>> Deleting record attendance: id={}", id);
        RecordAttendance recordAttendance = recordAttendanceRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Record attendance with id " + id + " does not exist"));
        recordAttendanceRepository.delete(recordAttendance);
        log.info(">>> Record attendance deleted successfully: id={}", id);
    }

    @Transactional(readOnly = true)
    public ResRecordAttendanceWeeklySummaryDTO fetchWeeklySummaryByUser(UUID userUuid, Integer schoolYear,
            Integer weekNumber) {
        log.info(">>> Fetching record attendance weekly summary by user: userUuid={}, schoolYear={}, weekNumber={}",
                userUuid, schoolYear, weekNumber);
        User user = resolveUser(userUuid);
        validateNonStudentUser(user);
        List<RecordAttendance> schoolYearRecords = recordAttendanceRepository.findByUserIdAndLessonStudyWeekSchoolYear(
                userUuid, schoolYear);
        return buildWeeklySummary(user, schoolYear, weekNumber, schoolYearRecords);
    }

    @Transactional(readOnly = true)
    public List<ResRecordAttendanceWeeklySummaryDTO> fetchWeeklySummaryForAllNonStudents(Integer schoolYear,
            Integer weekNumber) {
        log.info(">>> Fetching record attendance weekly summary for all non-students: schoolYear={}, weekNumber={}",
                schoolYear, weekNumber);
        List<RecordAttendance> schoolYearRecords = recordAttendanceRepository.findByLessonStudyWeekSchoolYear(schoolYear);
        return resolveNonStudentUsers().stream()
                .map(user -> buildWeeklySummary(user, schoolYear, weekNumber, schoolYearRecords))
                .toList();
    }
}
