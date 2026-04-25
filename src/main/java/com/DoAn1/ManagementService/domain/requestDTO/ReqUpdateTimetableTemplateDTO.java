package com.DoAn1.ManagementService.domain.requestDTO;

import java.time.LocalDate;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReqUpdateTimetableTemplateDTO {
    private String name;
    private Long gradeId;
    private Integer schoolYear;
    private LocalDate applyFrom;
    private Boolean active;
    private List<ReqTimetableTemplateItemDTO> items;
}
