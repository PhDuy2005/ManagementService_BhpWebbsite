package com.DoAn1.ManagementService.domain.requestDTO;

import java.time.LocalDate;
import java.util.UUID;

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
public class ReqCreateOnlineLectureDTO {
    @NotNull(message = "studyWeekId khong duoc de trong")
    private UUID studyWeekId;

    @NotNull(message = "gradeId khong duoc de trong")
    private Long gradeId;

    @NotBlank(message = "Ten lecture khong duoc de trong")
    private String name;

    private String overview;

    @NotBlank(message = "Link lecture khong duoc de trong")
    private String link;

    @NotNull(message = "validFrom khong duoc de trong")
    private LocalDate validFrom;

    @NotNull(message = "validTo khong duoc de trong")
    private LocalDate validTo;
}
