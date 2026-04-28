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
public class ResLearningFileDTO {
    @JsonProperty("file_uuid")
    private UUID id;
    @JsonProperty("file_name")
    private String name;
    @JsonProperty("grade")
    private ResGradeDTO grade;
    @JsonProperty("file_overview")
    private String overview;
    @JsonProperty("chapter")
    private String chapter;
    @JsonProperty("file_link")
    private String link;
    @JsonProperty("file_valid_from")
    private LocalDate validFrom;
    @JsonProperty("file_valid_to")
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
