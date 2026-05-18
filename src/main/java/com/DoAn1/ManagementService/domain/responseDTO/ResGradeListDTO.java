package com.DoAn1.ManagementService.domain.responseDTO;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResGradeListDTO {
    private Long totalActiveStudents;
    private List<ResGradeDTO> grades;
}
