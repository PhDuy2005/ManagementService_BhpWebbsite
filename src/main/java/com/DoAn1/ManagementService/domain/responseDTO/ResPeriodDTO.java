package com.DoAn1.ManagementService.domain.responseDTO;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.DoAn1.ManagementService.domain.table.enums.TuitionStatus;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResPeriodDTO {
    @JsonProperty("period_uuid")
    private UUID id;

    @JsonProperty("user_uuid")
    private UUID userUuid;

    @JsonProperty("student_id")
    private String studentId;

    @JsonProperty("week_left")
    private Integer weekLeft;

    @JsonProperty("number_of_week")
    private Integer numberOfWeek;

    @JsonProperty("grade")
    private ResGradeDTO grade;

    @JsonProperty("school_year")
    private Integer schoolYear;

    @JsonProperty("tuition")
    private BigDecimal tuition;

    @JsonProperty("tuition_status")
    private TuitionStatus tuitionStatus;

    @JsonProperty("enroll_date")
    private LocalDate enrollDate;

    @JsonProperty("estimate_expire_date")
    private LocalDate estimateExpireDate;

    @JsonProperty("debt")
    private BigDecimal debt;

    @JsonProperty("note")
    private String note;

    @JsonProperty("period_start_week")
    private Integer periodStartWeek;

    @JsonProperty("period_setting")
    private ResPeriodSettingDTO periodSetting;

    @JsonProperty("timetable_template")
    private ResTimetableTemplateDTO timetableTemplate;

    @JsonProperty("is_editted_from_setting")
    private Boolean isEdittedFromSetting;

    @JsonProperty("use_study_week_start_date")
    private Boolean useStudyWeekStartDate;

    @JsonProperty("created_at")
    private Instant createdAt;

    @JsonProperty("updated_at")
    private Instant updatedAt;

    @JsonProperty("created_by")
    private String createdBy;

    @JsonProperty("updated_by")
    private String updatedBy;
}
