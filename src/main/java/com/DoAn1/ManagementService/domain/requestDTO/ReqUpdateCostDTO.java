package com.DoAn1.ManagementService.domain.requestDTO;

import java.math.BigDecimal;
import java.util.UUID;

import com.DoAn1.ManagementService.domain.table.enums.CostPaidStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReqUpdateCostDTO {
    private String name;
    private UUID paidByUserUuid;
    private BigDecimal amount;
    private CostPaidStatus paidStatus;
    private BigDecimal debt;
    private UUID confirmedByUserUuid;
    private Long costTagId;
}
