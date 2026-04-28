package com.DoAn1.ManagementService.domain.responseDTO;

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
public class ResRecordAttendanceWeeklySummaryDTO {
    @JsonProperty("user_uuid")
    private UUID userUuid;
    @JsonProperty("user_fullname")
    private String fullName;
    @JsonProperty("user_email")
    private String email;
    @JsonProperty("role_name")
    private String roleName;
    @JsonProperty("week_uuid")
    private UUID weekUuid;
    @JsonProperty("week_number")
    private Integer weekNumber;
    @JsonProperty("school_year")
    private Integer schoolYear;
    @JsonProperty("lesson_type_summaries")
    private List<LessonTypeSummary> lessonTypeSummaries;
    @JsonProperty("total_records")
    private Integer totalRecords;
    @JsonProperty("total_lesson_time")
    private Integer totalLessonTime;
    @JsonProperty("total_overtime")
    private Integer totalOvertime;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class LessonTypeSummary {
        @JsonProperty("lesson_type_uuid")
        private UUID lessonTypeUuid;
        @JsonProperty("lesson_type_name")
        private String lessonTypeName;
        @JsonProperty("record_count")
        private Integer recordCount;
        @JsonProperty("total_lesson_time")
        private Integer totalLessonTime;
        @JsonProperty("total_overtime")
        private Integer totalOvertime;
        @JsonProperty("records")
        private List<ResRecordAttendanceDTO> records;
    }
}
