package com.DoAn1.ManagementService.domain.responseDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResGradeDTO {
    private Long id;
    private String name;
    private Long studentsInPeriodCount;
}
