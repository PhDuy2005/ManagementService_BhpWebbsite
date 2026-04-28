package com.DoAn1.ManagementService.domain.requestDTO;

import java.time.LocalDate;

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
public class ReqCreateLearningFileDTO {
    @NotBlank(message = "Ten file khong duoc de trong")
    private String name;

    @NotNull(message = "gradeId khong duoc de trong")
    private Long gradeId;

    private String overview;
    private String chapter;

    @NotBlank(message = "Link file khong duoc de trong")
    private String link;

    @NotNull(message = "validFrom khong duoc de trong")
    private LocalDate validFrom;

    @NotNull(message = "validTo khong duoc de trong")
    private LocalDate validTo;
}
