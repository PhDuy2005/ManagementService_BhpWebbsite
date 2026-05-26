package com.DoAn1.ManagementService.service;

import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateLessonDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateLessonStatusDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateLessonDTO;
import com.DoAn1.ManagementService.domain.enumeration.LessonStatus;
import com.DoAn1.ManagementService.domain.responseDTO.ResGradeDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResLessonDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResLessonEmployeeAssignmentDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResLessonTypeDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResStudyWeekDTO;
import com.DoAn1.ManagementService.domain.table.Grade;
import com.DoAn1.ManagementService.domain.table.Lesson;
import com.DoAn1.ManagementService.domain.table.LessonEmployeeAssignment;
import com.DoAn1.ManagementService.domain.table.LessonType;
import com.DoAn1.ManagementService.domain.table.StudyWeek;
import com.DoAn1.ManagementService.repository.AttendanceRepository;
import com.DoAn1.ManagementService.repository.GradeRepository;
import com.DoAn1.ManagementService.repository.LessonEmployeeAssignmentRepository;
import com.DoAn1.ManagementService.repository.LessonRepository;
import com.DoAn1.ManagementService.repository.LessonTypeRepository;
import com.DoAn1.ManagementService.repository.StudyWeekRepository;
import com.DoAn1.ManagementService.util.error.IdInvalidException;

@Service
public class LessonService {
    private static final Logger log = LoggerFactory.getLogger(LessonService.class);
    private final LessonRepository lessonRepository;
    private final StudyWeekRepository studyWeekRepository;
    private final LessonTypeRepository lessonTypeRepository;
    private final GradeRepository gradeRepository;
    private final LessonEmployeeAssignmentRepository lessonEmployeeAssignmentRepository;
    private final AttendanceRepository attendanceRepository;

    public LessonService(LessonRepository lessonRepository, StudyWeekRepository studyWeekRepository,
            LessonTypeRepository lessonTypeRepository, GradeRepository gradeRepository,
            LessonEmployeeAssignmentRepository lessonEmployeeAssignmentRepository,
            AttendanceRepository attendanceRepository) {
        this.lessonRepository = lessonRepository;
        this.studyWeekRepository = studyWeekRepository;
        this.lessonTypeRepository = lessonTypeRepository;
        this.gradeRepository = gradeRepository;
        this.lessonEmployeeAssignmentRepository = lessonEmployeeAssignmentRepository;
        this.attendanceRepository = attendanceRepository;
    }

    private ResLessonEmployeeAssignmentDTO convertAssignmentToDTO(LessonEmployeeAssignment assignment) {
        return ResLessonEmployeeAssignmentDTO.builder()
                .id(assignment.getId())
                .userUuid(assignment.getUser().getId())
                .fullName(assignment.getUser().getFullName())
                .email(assignment.getUser().getEmail())
                .roleName(assignment.getUser().getRole() == null ? null : assignment.getUser().getRole().getName())
                .createdAt(assignment.getCreatedAt())
                .updatedAt(assignment.getUpdatedAt())
                .createdBy(assignment.getCreatedBy())
                .updatedBy(assignment.getUpdatedBy())
                .build();
    }

    private StudyWeek resolveStudyWeek(UUID studyWeekId) {
        log.debug(">>> Resolving study week for lesson: studyWeekId={}", studyWeekId);
        return studyWeekRepository.findById(studyWeekId)
                .orElseThrow(() -> new IdInvalidException("Study week with id " + studyWeekId + " does not exist"));
    }

    private LessonType resolveLessonType(UUID lessonTypeId) {
        log.debug(">>> Resolving lesson type for lesson: lessonTypeId={}", lessonTypeId);
        return lessonTypeRepository.findById(lessonTypeId)
                .orElseThrow(() -> new IdInvalidException("Lesson type with id " + lessonTypeId + " does not exist"));
    }

    private Grade resolveGrade(Long gradeId) {
        log.debug(">>> Resolving grade for lesson: gradeId={}", gradeId);
        return gradeRepository.findById(gradeId)
                .orElseThrow(() -> new IdInvalidException("Grade with id " + gradeId + " does not exist"));
    }

    private void validateUniqueLesson(UUID lessonId, UUID studyWeekId, UUID lessonTypeId,
            java.time.LocalDate lessonDate, java.time.LocalTime lessonStartTime, Long gradeId) {
        lessonRepository.findByStudyWeekIdAndLessonTypeIdAndLessonDateAndLessonStartTimeAndGradeId(
                studyWeekId, lessonTypeId, lessonDate, lessonStartTime, gradeId)
                .ifPresent(existingLesson -> {
                    if (lessonId == null || !existingLesson.getId().equals(lessonId)) {
                        log.warn(
                                ">>> Lesson uniqueness validation failed: existingLessonId={}, studyWeekId={}, lessonTypeId={}, lessonDate={}, lessonStartTime={}, gradeId={}",
                                existingLesson.getId(), studyWeekId, lessonTypeId, lessonDate, lessonStartTime,
                                gradeId);
                        throw new IllegalArgumentException("Lesson bi trung voi du lieu da ton tai");
                    }
                });
    }

    private ResLessonDTO convertToDTO(Lesson lesson) {
        LessonStatus effectiveLessonStatus = resolveEffectiveLessonStatus(lesson);
        return ResLessonDTO.builder()
                .id(lesson.getId())
                .studyWeek(ResStudyWeekDTO.builder()
                        .id(lesson.getStudyWeek().getId())
                        .weekNumber(lesson.getStudyWeek().getWeekNumber())
                        .schoolYear(lesson.getStudyWeek().getSchoolYear())
                        .startDate(lesson.getStudyWeek().getStartDate())
                        .endDate(lesson.getStudyWeek().getEndDate())
                        .createdAt(lesson.getStudyWeek().getCreatedAt())
                        .updatedAt(lesson.getStudyWeek().getUpdatedAt())
                        .createdBy(lesson.getStudyWeek().getCreatedBy())
                        .updatedBy(lesson.getStudyWeek().getUpdatedBy())
                        .build())
                .lessonType(ResLessonTypeDTO.builder()
                        .id(lesson.getLessonType().getId())
                        .name(lesson.getLessonType().getName())
                        .lessonTime(lesson.getLessonType().getLessonTime())
                        .createdAt(lesson.getLessonType().getCreatedAt())
                        .updatedAt(lesson.getLessonType().getUpdatedAt())
                        .createdBy(lesson.getLessonType().getCreatedBy())
                        .updatedBy(lesson.getLessonType().getUpdatedBy())
                        .build())
                .grade(ResGradeDTO.builder()
                        .id(lesson.getGrade().getId())
                        .name(lesson.getGrade().getName())
                        .build())
                .lessonDate(lesson.getLessonDate())
                .lessonStartTime(lesson.getLessonStartTime())
                .realLessonLength(lesson.getRealLessonLength())
                .hasOccurred(effectiveLessonStatus != LessonStatus.NOT_STARTED)
                .lessonStatus(effectiveLessonStatus)
                .manualLessonStatus(lesson.getManualLessonStatus())
                .employeeAssignments(lesson.getEmployeeAssignments() == null ? List.of()
                        : lesson.getEmployeeAssignments().stream()
                                .map(this::convertAssignmentToDTO)
                                .toList())
                .createdAt(lesson.getCreatedAt())
                .updatedAt(lesson.getUpdatedAt())
                .createdBy(lesson.getCreatedBy())
                .updatedBy(lesson.getUpdatedBy())
                .build();
    }

    private LessonStatus resolveEffectiveLessonStatus(Lesson lesson) {
        if (lesson.getManualLessonStatus() != null) {
            return lesson.getManualLessonStatus();
        }
        boolean hasSuccessfulAttendance = attendanceRepository.existsByLessonId(lesson.getId());
        if (!hasSuccessfulAttendance) {
            return LessonStatus.NOT_STARTED;
        }
        if (lesson.getRealLessonLength() != null && lesson.getRealLessonLength() > 0) {
            return LessonStatus.COMPLETED;
        }
        return LessonStatus.IN_PROGRESS;
    }

    @Transactional
    public ResLessonDTO createLesson(ReqCreateLessonDTO request) {
        log.info(">>> Creating lesson: studyWeekId={}, lessonTypeId={}, gradeId={}, lessonDate={}, lessonStartTime={}",
                request.getStudyWeekId(), request.getLessonTypeId(), request.getGradeId(), request.getLessonDate(),
                request.getLessonStartTime());
        validateUniqueLesson(null, request.getStudyWeekId(), request.getLessonTypeId(), request.getLessonDate(),
                request.getLessonStartTime(), request.getGradeId());

        Lesson lesson = Lesson.builder()
                .studyWeek(resolveStudyWeek(request.getStudyWeekId()))
                .lessonType(resolveLessonType(request.getLessonTypeId()))
                .grade(resolveGrade(request.getGradeId()))
                .lessonDate(request.getLessonDate())
                .lessonStartTime(request.getLessonStartTime())
                .realLessonLength(request.getRealLessonLength())
                .build();

        Lesson savedLesson = lessonRepository.save(lesson);
        log.info(">>> Lesson created successfully: id={}", savedLesson.getId());
        return convertToDTO(savedLesson);
    }

    @Transactional(readOnly = true)
    public List<ResLessonDTO> fetchAllLessons() {
        log.debug(">>> Fetching all lessons");
        return lessonRepository.findAll().stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResLessonDTO fetchLessonById(UUID id) {
        log.debug(">>> Fetching lesson by id: id={}", id);
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Lesson with id " + id + " does not exist"));
        return convertToDTO(lesson);
    }

    @Transactional
    public ResLessonDTO updateLesson(UUID id, ReqUpdateLessonDTO request) {
        log.info(">>> Updating lesson: id={}", id);
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Lesson with id " + id + " does not exist"));

        StudyWeek studyWeek = request.getStudyWeekId() != null ? resolveStudyWeek(request.getStudyWeekId())
                : lesson.getStudyWeek();
        LessonType lessonType = request.getLessonTypeId() != null ? resolveLessonType(request.getLessonTypeId())
                : lesson.getLessonType();
        Grade grade = request.getGradeId() != null ? resolveGrade(request.getGradeId()) : lesson.getGrade();
        java.time.LocalDate lessonDate = request.getLessonDate() != null ? request.getLessonDate() : lesson.getLessonDate();
        java.time.LocalTime lessonStartTime = request.getLessonStartTime() != null ? request.getLessonStartTime()
                : lesson.getLessonStartTime();
        Integer realLessonLength = request.getRealLessonLength() != null ? request.getRealLessonLength()
                : lesson.getRealLessonLength();

        validateUniqueLesson(id, studyWeek.getId(), lessonType.getId(), lessonDate, lessonStartTime, grade.getId());

        lesson.setStudyWeek(studyWeek);
        lesson.setLessonType(lessonType);
        lesson.setGrade(grade);
        lesson.setLessonDate(lessonDate);
        lesson.setLessonStartTime(lessonStartTime);
        lesson.setRealLessonLength(realLessonLength);

        Lesson savedLesson = lessonRepository.save(lesson);
        log.info(">>> Lesson updated successfully: id={}", savedLesson.getId());
        return convertToDTO(savedLesson);
    }

    @Transactional
    public ResLessonDTO updateLessonStatus(UUID id, ReqUpdateLessonStatusDTO request) {
        log.info(">>> Updating lesson status manually: id={}, lessonStatus={}", id, request.getLessonStatus());
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Lesson with id " + id + " does not exist"));
        lesson.setManualLessonStatus(request.getLessonStatus());
        Lesson savedLesson = lessonRepository.save(lesson);
        log.info(">>> Lesson manual status updated successfully: id={}, lessonStatus={}", savedLesson.getId(),
                savedLesson.getManualLessonStatus());
        return convertToDTO(savedLesson);
    }

    @Transactional
    public void deleteLesson(UUID id) {
        log.info(">>> Deleting lesson: id={}", id);
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Lesson with id " + id + " does not exist"));
        lessonEmployeeAssignmentRepository.deleteByLessonId(id);
        lessonRepository.delete(lesson);
        log.info(">>> Lesson deleted successfully: id={}", id);
    }
}
