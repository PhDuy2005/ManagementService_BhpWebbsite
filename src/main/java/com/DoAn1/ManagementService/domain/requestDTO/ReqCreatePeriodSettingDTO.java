package com.DoAn1.ManagementService.domain.requestDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReqCreatePeriodSettingDTO {
    @NotBlank(message = "Ten period setting khong duoc de trong")
    private String name;

    @NotNull(message = "numberOfWeek khong duoc de trong")
    @Min(value = 1, message = "numberOfWeek phai lon hon 0")
    private Integer numberOfWeek;

    @NotNull(message = "gradeId khong duoc de trong")
    private Long gradeId;

    @NotNull(message = "applyFrom khong duoc de trong")
    private LocalDate applyFrom;

    @NotNull(message = "schoolYear khong duoc de trong")
    private Integer schoolYear;

    @NotNull(message = "tuition khong duoc de trong")
    private BigDecimal tuition;

    private List<ReqPeriodSettingLessonTypeItemDTO> lessonTypeConfigs;
}
