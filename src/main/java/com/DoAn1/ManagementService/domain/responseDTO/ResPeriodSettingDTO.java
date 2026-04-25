package com.DoAn1.ManagementService.domain.responseDTO;

import java.math.BigDecimal;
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
public class ResPeriodSettingDTO {
    @JsonProperty("uuid_period_setting")
    private UUID id;

    @JsonProperty("period_setting_name")
    private String name;

    @JsonProperty("number_of_week")
    private Integer numberOfWeek;

    @JsonProperty("grade")
    private ResGradeDTO grade;

    @JsonProperty("apply_from")
    private LocalDate applyFrom;

    @JsonProperty("school_year")
    private Integer schoolYear;

    @JsonProperty("tuition")
    private BigDecimal tuition;

    @JsonProperty("lesson_type_configs")
    private List<ResPeriodSettingLessonTypeDTO> lessonTypeConfigs;

    @JsonProperty("created_at")
    private Instant createdAt;

    @JsonProperty("updated_at")
    private Instant updatedAt;

    @JsonProperty("created_by")
    private String createdBy;

    @JsonProperty("updated_by")
    private String updatedBy;
}
