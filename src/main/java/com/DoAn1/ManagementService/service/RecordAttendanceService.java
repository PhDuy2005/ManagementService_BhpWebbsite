package com.DoAn1.ManagementService.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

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
import com.DoAn1.ManagementService.domain.table.User;
import com.DoAn1.ManagementService.repository.LessonRepository;
import com.DoAn1.ManagementService.repository.RecordAttendanceRepository;
import com.DoAn1.ManagementService.repository.UserRepository;
import com.DoAn1.ManagementService.util.error.IdInvalidException;

@Service
public class RecordAttendanceService {
    private static final String STUDENT_ROLE_NAME = "STUDENT";
    private static final Logger log = LoggerFactory.getLogger(RecordAttendanceService.class);

    private final RecordAttendanceRepository recordAttendanceRepository;
    private final UserRepository userRepository;
    private final LessonRepository lessonRepository;

    public RecordAttendanceService(RecordAttendanceRepository recordAttendanceRepository, UserRepository userRepository,
            LessonRepository lessonRepository) {
        this.recordAttendanceRepository = recordAttendanceRepository;
        this.userRepository = userRepository;
        this.lessonRepository = lessonRepository;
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
                .lessonTime(request.getLessonTime())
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
        Integer lessonTime = request.getLessonTime() != null ? request.getLessonTime() : recordAttendance.getLessonTime();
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
