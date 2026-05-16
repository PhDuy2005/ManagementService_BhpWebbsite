package com.DoAn1.ManagementService.domain.responseDTO;

import java.time.LocalDate;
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
public class ResAttendanceWeeklyLessonGroupedDTO {
    @JsonProperty("week_uuid")
    private UUID weekUuid;

    @JsonProperty("week_number")
    private Integer weekNumber;

    @JsonProperty("school_year")
    private Integer schoolYear;

    @JsonProperty("lesson_type_groups")
    private List<LessonTypeGroup> lessonTypeGroups;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class LessonTypeGroup {
        @JsonProperty("lesson_type_uuid")
        private UUID lessonTypeUuid;

        @JsonProperty("lesson_type_name")
        private String lessonTypeName;

        @JsonProperty("lessons")
        private List<LessonItem> lessons;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class LessonItem {
        @JsonProperty("lesson_uuid")
        private UUID lessonUuid;

        @JsonProperty("lesson_date")
        private LocalDate lessonDate;

        @JsonProperty("lesson_start_time")
        private LocalTime lessonStartTime;

        @JsonProperty("student_attendance_count")
        private Long studentAttendanceCount;
    }
}
