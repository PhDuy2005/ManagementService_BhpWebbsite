package com.DoAn1.ManagementService.domain.requestDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReqUpdatePeriodSettingDTO {
    private String name;

    @Min(value = 1, message = "numberOfWeek phai lon hon 0")
    private Integer numberOfWeek;

    private Long gradeId;
    private LocalDate applyFrom;
    private Integer schoolYear;
    private BigDecimal tuition;
    private List<ReqPeriodSettingLessonTypeItemDTO> lessonTypeConfigs;
}
