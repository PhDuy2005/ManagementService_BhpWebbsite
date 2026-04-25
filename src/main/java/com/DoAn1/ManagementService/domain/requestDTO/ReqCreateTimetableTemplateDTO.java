package com.DoAn1.ManagementService.domain.requestDTO;

import java.time.LocalDate;
import java.util.List;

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
public class ReqCreateTimetableTemplateDTO {
    @NotBlank(message = "Ten timetable template khong duoc de trong")
    private String name;

    @NotNull(message = "gradeId khong duoc de trong")
    private Long gradeId;

    @NotNull(message = "schoolYear khong duoc de trong")
    private Integer schoolYear;

    @NotNull(message = "applyFrom khong duoc de trong")
    private LocalDate applyFrom;

    private Boolean active;

    private List<ReqTimetableTemplateItemDTO> items;
}
