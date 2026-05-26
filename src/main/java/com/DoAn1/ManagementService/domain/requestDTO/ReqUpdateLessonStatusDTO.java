package com.DoAn1.ManagementService.domain.requestDTO;

import com.DoAn1.ManagementService.domain.enumeration.LessonStatus;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReqUpdateLessonStatusDTO {
    @NotNull(message = "lessonStatus khong duoc de trong")
    private LessonStatus lessonStatus;
}
