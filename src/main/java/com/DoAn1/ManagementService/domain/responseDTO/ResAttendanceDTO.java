package com.DoAn1.ManagementService.domain.responseDTO;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResAttendanceDTO {
    @JsonProperty("attendance_uuid")
    private UUID id;

    @JsonProperty("attendance_time")
    private LocalDateTime attendanceTime;

    @JsonProperty("student")
    private StudentInfo student;

    @JsonProperty("lesson")
    private LessonInfo lesson;

    @JsonProperty("previous_same_week_lesson_type_attendance")
    private PreviousAttendanceInfo previousAttendance;

    @JsonProperty("created_at")
    private Instant createdAt;

    @JsonProperty("updated_at")
    private Instant updatedAt;

    @JsonProperty("created_by")
    private String createdBy;

    @JsonProperty("updated_by")
    private String updatedBy;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class StudentInfo {
        @JsonProperty("user_uuid")
        private UUID userUuid;

        @JsonProperty("student_id")
        private String studentId;

        @JsonProperty("user_fullname")
        private String fullName;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class LessonInfo {
        @JsonProperty("lesson_uuid")
        private UUID lessonUuid;

        @JsonProperty("week_uuid")
        private UUID weekUuid;

        @JsonProperty("week_number")
        private Integer weekNumber;

        @JsonProperty("school_year")
        private Integer schoolYear;

        @JsonProperty("lesson_type_uuid")
        private UUID lessonTypeUuid;

        @JsonProperty("lesson_type_name")
        private String lessonTypeName;

        @JsonProperty("lesson_date")
        private LocalDate lessonDate;

        @JsonProperty("lesson_start_time")
        private LocalTime lessonStartTime;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PreviousAttendanceInfo {
        @JsonProperty("attendance_uuid")
        private UUID attendanceUuid;

        @JsonProperty("lesson_uuid")
        private UUID lessonUuid;

        @JsonProperty("attendance_time")
        private LocalDateTime attendanceTime;

        @JsonProperty("lesson_date")
        private LocalDate lessonDate;

        @JsonProperty("lesson_start_time")
        private LocalTime lessonStartTime;
    }
}
