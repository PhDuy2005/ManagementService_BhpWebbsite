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
public class ResBulkAttendanceDTO {
    @JsonProperty("lesson_uuid")
    private UUID lessonUuid;

    @JsonProperty("school_year")
    private Integer schoolYear;

    @JsonProperty("week_number")
    private Integer weekNumber;

    @JsonProperty("requested_student_ids")
    private List<String> requestedStudentIds;

    @JsonProperty("success_count")
    private Integer successCount;

    @JsonProperty("failure_count")
    private Integer failureCount;

    @JsonProperty("successes")
    private List<ResAttendanceDTO> successes;

    @JsonProperty("failures")
    private List<FailureItem> failures;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class FailureItem {
        @JsonProperty("student_id")
        private String studentId;

        @JsonProperty("message")
        private String message;
    }
}
