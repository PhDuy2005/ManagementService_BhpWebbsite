package com.DoAn1.ManagementService.domain.responseDTO;

import java.time.DayOfWeek;
import java.time.LocalTime;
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
public class ResEmployeeRATemplateItemDTO {
    @JsonProperty("employee_ra_template_item_uuid")
    private UUID id;

    @JsonProperty("lesson_type_uuid")
    private UUID lessonTypeId;

    @JsonProperty("lesson_type_name")
    private String lessonTypeName;

    @JsonProperty("user_uuid")
    private UUID userUuid;

    @JsonProperty("full_name")
    private String fullName;

    @JsonProperty("email")
    private String email;

    @JsonProperty("role_name")
    private String roleName;

    @JsonProperty("day_of_week")
    private DayOfWeek dayOfWeek;

    @JsonProperty("start_time")
    private LocalTime startTime;

    @JsonProperty("sort_order")
    private Integer sortOrder;
}
