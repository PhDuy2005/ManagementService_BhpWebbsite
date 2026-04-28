package com.DoAn1.ManagementService.domain.requestDTO;

import java.util.Set;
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
public class ReqCreatePenaltyDTO {
    @NotNull(message = "lessonUuid khong duoc de trong")
    private UUID lessonUuid;

    @NotNull(message = "userUuid khong duoc de trong")
    private UUID userUuid;

    @NotBlank(message = "Noi dung phat khong duoc de trong")
    private String content;

    private Set<Long> tagIds;
}
