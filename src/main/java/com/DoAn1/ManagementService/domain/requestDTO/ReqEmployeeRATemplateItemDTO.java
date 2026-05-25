package com.DoAn1.ManagementService.domain.requestDTO;

import java.time.DayOfWeek;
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
public class ReqEmployeeRATemplateItemDTO {
    @NotNull(message = "lessonTypeId khong duoc de trong")
    private UUID lessonTypeId;

    @NotNull(message = "userUuid khong duoc de trong")
    private UUID userUuid;

    @NotNull(message = "dayOfWeek khong duoc de trong")
    private DayOfWeek dayOfWeek;

    @NotNull(message = "startTime khong duoc de trong")
    private LocalTime startTime;

    @NotNull(message = "sortOrder khong duoc de trong")
    @Min(value = 1, message = "sortOrder phai lon hon 0")
    private Integer sortOrder;
}
