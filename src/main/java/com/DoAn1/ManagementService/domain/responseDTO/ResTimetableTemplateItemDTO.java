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
public class ResTimetableTemplateItemDTO {
    @JsonProperty("timetable_template_item_uuid")
    private UUID id;

    @JsonProperty("lesson_type_uuid")
    private UUID lessonTypeId;

    @JsonProperty("lesson_type_name")
    private String lessonTypeName;

    @JsonProperty("day_of_week")
    private DayOfWeek dayOfWeek;

    @JsonProperty("start_time")
    private LocalTime startTime;

    @JsonProperty("sort_order")
    private Integer sortOrder;
}
