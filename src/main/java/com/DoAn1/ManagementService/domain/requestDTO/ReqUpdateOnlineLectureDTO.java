package com.DoAn1.ManagementService.domain.requestDTO;

import java.time.LocalDate;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReqUpdateOnlineLectureDTO {
    private UUID studyWeekId;
    private Long gradeId;
    private String name;
    private String overview;
    private String link;
    private LocalDate validFrom;
    private LocalDate validTo;
}
