package com.DoAn1.ManagementService.domain.requestDTO;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReqBulkCreateAttendanceDTO {
    @NotNull(message = "lessonUuid khong duoc de trong")
    private UUID lessonUuid;

    @NotBlank(message = "studentIds khong duoc de trong")
    private String studentIds;

    private LocalDateTime attendanceTime;
}
