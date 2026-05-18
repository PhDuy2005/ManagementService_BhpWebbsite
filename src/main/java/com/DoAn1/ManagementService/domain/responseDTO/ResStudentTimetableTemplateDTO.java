package com.DoAn1.ManagementService.domain.responseDTO;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResStudentTimetableTemplateDTO {
    private Long gradeId;
    private String gradeName;
    private LocalDate expiredDate;
    private ResTimetableTemplateDTO timetableTemplate;
}
