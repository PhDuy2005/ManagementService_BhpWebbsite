package com.DoAn1.ManagementService.domain.requestDTO;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReqUpdateLessonDTO {
    private UUID studyWeekId;
    private UUID lessonTypeId;
    private Long gradeId;
    private LocalDate lessonDate;
    private LocalTime lessonStartTime;

    @Min(value = 0, message = "realLessonLength khong duoc nho hon 0")
    private Integer realLessonLength;
}
