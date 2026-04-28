package com.DoAn1.ManagementService.domain.requestDTO;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReqUpdateLearningFileDTO {
    private String name;
    private Long gradeId;
    private String overview;
    private String chapter;
    private String link;
    private LocalDate validFrom;
    private LocalDate validTo;
}
