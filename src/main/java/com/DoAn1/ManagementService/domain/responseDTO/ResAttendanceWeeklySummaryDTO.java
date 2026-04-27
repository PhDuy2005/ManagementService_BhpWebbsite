package com.DoAn1.ManagementService.domain.responseDTO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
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
public class ResAttendanceWeeklySummaryDTO {
    @JsonProperty("user_uuid")
    private UUID userUuid;

    @JsonProperty("student_id")
    private String studentId;

    @JsonProperty("user_fullname")
    private String fullName;

    @JsonProperty("week_uuid")
    private UUID weekUuid;

    @JsonProperty("week_number")
    private Integer weekNumber;

    @JsonProperty("school_year")
    private Integer schoolYear;

    @JsonProperty("week_start_date")
    private LocalDate weekStartDate;

    @JsonProperty("week_end_date")
    private LocalDate weekEndDate;

    @JsonProperty("total_required_lesson_types")
    private Integer totalRequiredLessonTypes;

    @JsonProperty("attended_lesson_types")
    private Integer attendedLessonTypes;

    @JsonProperty("absent_lesson_types")
    private Integer absentLessonTypes;

    @JsonProperty("lesson_type_summaries")
    private List<LessonTypeSummary> lessonTypeSummaries;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class LessonTypeSummary {
        @JsonProperty("lesson_type_uuid")
        private UUID lessonTypeUuid;

        @JsonProperty("lesson_type_name")
        private String lessonTypeName;

        @JsonProperty("required_minimum")
        private Integer requiredMinimum;

        @JsonProperty("attendance_count")
        private Integer attendanceCount;

        @JsonProperty("attended")
        private Boolean attended;

        @JsonProperty("attendance_records")
        private List<AttendanceRecord> attendanceRecords;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AttendanceRecord {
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
