package com.DoAn1.ManagementService.domain.requestDTO;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReqUpdateAttendanceDTO {
    private UUID userUuid;
    private UUID lessonUuid;
    private LocalDateTime attendanceTime;
}
