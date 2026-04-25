package com.DoAn1.ManagementService.domain.requestDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import com.DoAn1.ManagementService.domain.table.enums.TuitionStatus;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReqCreatePeriodDTO {
    @NotNull(message = "userUuid khong duoc de trong")
    private UUID userUuid;

    private UUID periodSettingId;
    private UUID timetableTemplateId;
    private Long gradeId;

    @Min(value = 1, message = "weekLeft phai lon hon 0")
    private Integer weekLeft;

    @Min(value = 1, message = "numberOfWeek phai lon hon 0")
    private Integer numberOfWeek;

    private Integer schoolYear;
    private BigDecimal tuition;

    @NotNull(message = "tuitionStatus khong duoc de trong")
    private TuitionStatus tuitionStatus;

    @NotNull(message = "enrollDate khong duoc de trong")
    private LocalDate enrollDate;

    private BigDecimal debt;
    private String note;
    private Integer periodStartWeek;
    private Boolean useStudyWeekStartDate;
}
