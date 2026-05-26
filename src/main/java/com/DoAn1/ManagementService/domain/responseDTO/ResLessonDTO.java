package com.DoAn1.ManagementService.domain.responseDTO;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import com.DoAn1.ManagementService.domain.enumeration.LessonStatus;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResLessonDTO {
    @JsonProperty("lesson_uuid")
    private UUID id;

    @JsonProperty("study_week")
    private ResStudyWeekDTO studyWeek;

    @JsonProperty("lesson_type")
    private ResLessonTypeDTO lessonType;

    @JsonProperty("grade")
    private ResGradeDTO grade;

    @JsonProperty("lesson_date")
    private LocalDate lessonDate;

    @JsonProperty("lesson_start_time")
    private LocalTime lessonStartTime;

    @JsonProperty("real_lesson_length")
    private Integer realLessonLength;

    @JsonProperty("has_occurred")
    private Boolean hasOccurred;

    @JsonProperty("lesson_status")
    private LessonStatus lessonStatus;

    @JsonProperty("manual_lesson_status")
    private LessonStatus manualLessonStatus;

    @JsonProperty("employee_assignments")
    private List<ResLessonEmployeeAssignmentDTO> employeeAssignments;

    @JsonProperty("created_at")
    private Instant createdAt;

    @JsonProperty("updated_at")
    private Instant updatedAt;

    @JsonProperty("created_by")
    private String createdBy;

    @JsonProperty("updated_by")
    private String updatedBy;
}
