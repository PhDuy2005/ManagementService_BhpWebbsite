package com.DoAn1.ManagementService.domain.responseDTO;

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
public class ResPeriodSettingLessonTypeDTO {
    @JsonProperty("pslt_uuid")
    private UUID id;

    @JsonProperty("lesson_type_uuid")
    private UUID lessonTypeId;

    @JsonProperty("lesson_type_name")
    private String lessonTypeName;

    @JsonProperty("lesson_time")
    private Integer lessonTime;

    @JsonProperty("lessons_per_week")
    private Integer lessonsPerWeek;

    @JsonProperty("sort_order")
    private Integer sortOrder;
}
