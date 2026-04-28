package com.DoAn1.ManagementService.domain.requestDTO;

import java.math.BigDecimal;
import java.util.UUID;

import com.DoAn1.ManagementService.domain.table.enums.CostPaidStatus;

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
public class ReqCreateCostDTO {
    @NotBlank(message = "Ten cost khong duoc de trong")
    private String name;

    @NotNull(message = "paidByUserUuid khong duoc de trong")
    private UUID paidByUserUuid;

    @NotNull(message = "amount khong duoc de trong")
    private BigDecimal amount;

    @NotNull(message = "paidStatus khong duoc de trong")
    private CostPaidStatus paidStatus;

    @NotNull(message = "debt khong duoc de trong")
    private BigDecimal debt;

    private UUID confirmedByUserUuid;
    private Long costTagId;
}
