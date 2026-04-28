package com.DoAn1.ManagementService.domain.responseDTO;

import java.time.Instant;
import java.time.LocalDate;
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
public class ResOnlineLectureDTO {
    @JsonProperty("lecture_uuid")
    private UUID id;
    @JsonProperty("study_week")
    private ResStudyWeekDTO studyWeek;
    @JsonProperty("grade")
    private ResGradeDTO grade;
    @JsonProperty("lecture_name")
    private String name;
    @JsonProperty("lecture_overview")
    private String overview;
    @JsonProperty("lecture_link")
    private String link;
    @JsonProperty("lecture_valid_from")
    private LocalDate validFrom;
    @JsonProperty("lecture_valid_to")
    private LocalDate validTo;
    @JsonProperty("created_at")
    private Instant createdAt;
    @JsonProperty("updated_at")
    private Instant updatedAt;
    @JsonProperty("created_by")
    private String createdBy;
    @JsonProperty("updated_by")
    private String updatedBy;
}
