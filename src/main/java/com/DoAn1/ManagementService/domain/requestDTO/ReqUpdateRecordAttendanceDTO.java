package com.DoAn1.ManagementService.domain.requestDTO;

import java.time.LocalDateTime;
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
public class ReqUpdateRecordAttendanceDTO {
    private UUID userUuid;
    private UUID lessonUuid;
    private LocalDateTime recordAttendanceTime;

    @Min(value = 0, message = "lessonTime khong duoc nho hon 0")
    private Integer lessonTime;

    @Min(value = 0, message = "overtime khong duoc nho hon 0")
    private Integer overtime;
}
