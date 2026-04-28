package com.DoAn1.ManagementService.domain.requestDTO;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReqCreateCostTagDTO {
    @NotBlank(message = "Ten cost tag khong duoc de trong")
    private String name;
}
