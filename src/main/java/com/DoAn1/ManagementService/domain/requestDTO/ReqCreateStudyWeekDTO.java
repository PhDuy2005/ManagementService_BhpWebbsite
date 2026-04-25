package com.DoAn1.ManagementService.domain.requestDTO;

import java.time.LocalDate;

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
public class ReqCreateStudyWeekDTO {
    @NotNull(message = "So thu tuan khong duoc de trong")
    @Min(value = 1, message = "So thu tuan phai lon hon 0")
    private Integer weekNumber;

    @NotNull(message = "Nam hoc khong duoc de trong")
    private Integer schoolYear;

    private LocalDate startDate;

    private LocalDate endDate;
}
