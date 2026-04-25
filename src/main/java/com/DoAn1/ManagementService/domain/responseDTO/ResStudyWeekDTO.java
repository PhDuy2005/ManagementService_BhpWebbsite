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
public class ResStudyWeekDTO {
    @JsonProperty("week_uuid")
    private UUID id;

    @JsonProperty("week_number")
    private Integer weekNumber;

    @JsonProperty("school_year")
    private Integer schoolYear;

    @JsonProperty("week_start_date")
    private LocalDate startDate;

    @JsonProperty("week_end_date")
    private LocalDate endDate;

    @JsonProperty("created_at")
    private Instant createdAt;

    @JsonProperty("updated_at")
    private Instant updatedAt;

    @JsonProperty("created_by")
    private String createdBy;

    @JsonProperty("updated_by")
    private String updatedBy;
}
