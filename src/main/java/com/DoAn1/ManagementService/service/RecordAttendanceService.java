package com.DoAn1.ManagementService.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateRecordAttendanceDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateRecordAttendanceDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResRecordAttendanceDTO;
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
        return userRepository.findById(userUuid)
                .orElseThrow(() -> new IdInvalidException("User with user_uuid " + userUuid + " does not exist"));
    }

    private Lesson resolveLesson(UUID lessonUuid) {
        return lessonRepository.findById(lessonUuid)
                .orElseThrow(() -> new IdInvalidException("Lesson with id " + lessonUuid + " does not exist"));
    }

    private void validateNonStudentUser(User user) {
        if (user.getRole() == null) {
            throw new IllegalArgumentException("User chua co role, khong the ghi record attendance");
        }
        if (STUDENT_ROLE_NAME.equalsIgnoreCase(user.getRole().getName())) {
            throw new IllegalArgumentException("Record attendance khong ap dung cho student");
        }
    }

    private void validateUniqueRecordAttendance(UUID recordAttendanceId, UUID userId, UUID lessonId) {
        recordAttendanceRepository.findByUserIdAndLessonId(userId, lessonId)
                .ifPresent(existingRecord -> {
                    if (recordAttendanceId == null || !existingRecord.getId().equals(recordAttendanceId)) {
                        throw new IllegalArgumentException("Nhan su da co record attendance cho lesson nay");
                    }
                });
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

    @Transactional
    public ResRecordAttendanceDTO createRecordAttendance(ReqCreateRecordAttendanceDTO request) {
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

        return convertToDTO(recordAttendanceRepository.save(recordAttendance));
    }

    @Transactional(readOnly = true)
    public List<ResRecordAttendanceDTO> fetchAllRecordAttendances() {
        return recordAttendanceRepository.findAll().stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResRecordAttendanceDTO fetchRecordAttendanceById(UUID id) {
        RecordAttendance recordAttendance = recordAttendanceRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Record attendance with id " + id + " does not exist"));
        return convertToDTO(recordAttendance);
    }

    @Transactional
    public ResRecordAttendanceDTO updateRecordAttendance(UUID id, ReqUpdateRecordAttendanceDTO request) {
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

        return convertToDTO(recordAttendanceRepository.save(recordAttendance));
    }

    @Transactional
    public void deleteRecordAttendance(UUID id) {
        RecordAttendance recordAttendance = recordAttendanceRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Record attendance with id " + id + " does not exist"));
        recordAttendanceRepository.delete(recordAttendance);
    }
}
