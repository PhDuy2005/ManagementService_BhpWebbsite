package com.DoAn1.ManagementService.domain.requestDTO;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReqCreateLessonDTO {
    @NotNull(message = "studyWeekId khong duoc de trong")
    private UUID studyWeekId;

    @NotNull(message = "lessonTypeId khong duoc de trong")
    private UUID lessonTypeId;

    @NotNull(message = "gradeId khong duoc de trong")
    private Long gradeId;

    @NotNull(message = "lessonDate khong duoc de trong")
    private LocalDate lessonDate;

    @NotNull(message = "lessonStartTime khong duoc de trong")
    private LocalTime lessonStartTime;

    @NotNull(message = "realLessonLength khong duoc de trong")
    @Min(value = 0, message = "realLessonLength khong duoc nho hon 0")
    private Integer realLessonLength;
}
