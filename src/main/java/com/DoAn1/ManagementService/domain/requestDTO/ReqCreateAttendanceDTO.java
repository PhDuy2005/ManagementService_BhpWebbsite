package com.DoAn1.ManagementService.domain.requestDTO;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReqCreateAttendanceDTO {
    @NotNull(message = "userUuid khong duoc de trong")
    private UUID userUuid;

    @NotNull(message = "lessonUuid khong duoc de trong")
    private UUID lessonUuid;

    private LocalDateTime attendanceTime;
}
