package com.DoAn1.ManagementService.domain.requestDTO;

import java.time.LocalDateTime;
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
public class ReqCreateRecordAttendanceDTO {
    @NotNull(message = "userUuid khong duoc de trong")
    private UUID userUuid;

    @NotNull(message = "lessonUuid khong duoc de trong")
    private UUID lessonUuid;

    private LocalDateTime recordAttendanceTime;

    @NotNull(message = "lessonTime khong duoc de trong")
    @Min(value = 0, message = "lessonTime khong duoc nho hon 0")
    private Integer lessonTime;

    @NotNull(message = "overtime khong duoc de trong")
    @Min(value = 0, message = "overtime khong duoc nho hon 0")
    private Integer overtime;
}
