package com.DoAn1.ManagementService.domain.requestDTO;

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
public class ReqPeriodSettingLessonTypeItemDTO {
    @NotNull(message = "lessonTypeId khong duoc de trong")
    private java.util.UUID lessonTypeId;

    @NotNull(message = "lessonsPerWeek khong duoc de trong")
    @Min(value = 1, message = "lessonsPerWeek phai lon hon 0")
    private Integer lessonsPerWeek;

    @NotNull(message = "sortOrder khong duoc de trong")
    @Min(value = 1, message = "sortOrder phai lon hon 0")
    private Integer sortOrder;
}
