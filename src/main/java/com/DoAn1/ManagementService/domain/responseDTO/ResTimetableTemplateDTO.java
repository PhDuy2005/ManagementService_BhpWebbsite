package com.DoAn1.ManagementService.domain.responseDTO;

import java.time.Instant;
import java.time.LocalDate;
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
public class ResTimetableTemplateDTO {
    @JsonProperty("timetable_template_uuid")
    private UUID id;

    @JsonProperty("timetable_template_name")
    private String name;

    @JsonProperty("grade")
    private ResGradeDTO grade;

    @JsonProperty("school_year")
    private Integer schoolYear;

    @JsonProperty("apply_from")
    private LocalDate applyFrom;

    @JsonProperty("active")
    private Boolean active;

    @JsonProperty("items")
    private List<ResTimetableTemplateItemDTO> items;

    @JsonProperty("created_at")
    private Instant createdAt;

    @JsonProperty("updated_at")
    private Instant updatedAt;

    @JsonProperty("created_by")
    private String createdBy;

    @JsonProperty("updated_by")
    private String updatedBy;
}
