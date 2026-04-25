package com.DoAn1.ManagementService.domain.requestDTO;

import jakarta.validation.constraints.Min;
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
public class ReqCreateLessonTypeDTO {
    @NotBlank(message = "Ten loai buoi hoc khong duoc de trong")
    private String name;

    @NotNull(message = "Thoi luong khong duoc de trong")
    @Min(value = 1, message = "Thoi luong phai lon hon 0")
    private Integer lessonTime;
}
