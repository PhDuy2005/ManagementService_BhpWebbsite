package com.DoAn1.ManagementService.domain.responseDTO;

import java.time.Instant;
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
public class ResEmployeeRATemplateDTO {
    @JsonProperty("employee_ra_template_uuid")
    private UUID id;

    @JsonProperty("employee_ra_template_name")
    private String name;

    @JsonProperty("timetable_template_uuid")
    private UUID timetableTemplateId;

    @JsonProperty("timetable_template_name")
    private String timetableTemplateName;

    @JsonProperty("items")
    private List<ResEmployeeRATemplateItemDTO> items;

    @JsonProperty("created_at")
    private Instant createdAt;

    @JsonProperty("updated_at")
    private Instant updatedAt;

    @JsonProperty("created_by")
    private String createdBy;

    @JsonProperty("updated_by")
    private String updatedBy;
}
