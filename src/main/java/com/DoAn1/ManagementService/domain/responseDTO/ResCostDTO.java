package com.DoAn1.ManagementService.domain.responseDTO;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.DoAn1.ManagementService.domain.table.enums.CostPaidStatus;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResCostDTO {
    @JsonProperty("cost_uuid")
    private UUID id;
    @JsonProperty("cost_name")
    private String name;
    @JsonProperty("paid_by_user")
    private UserInfo paidByUser;
    @JsonProperty("amount")
    private BigDecimal amount;
    @JsonProperty("cost_paid_status")
    private CostPaidStatus paidStatus;
    @JsonProperty("debt")
    private BigDecimal debt;
    @JsonProperty("confirmed_by_user")
    private UserInfo confirmedByUser;
    @JsonProperty("cost_tag")
    private ResCostTagDTO tag;
    @JsonProperty("created_at")
    private Instant createdAt;
    @JsonProperty("updated_at")
    private Instant updatedAt;
    @JsonProperty("created_by")
    private String createdBy;
    @JsonProperty("updated_by")
    private String updatedBy;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UserInfo {
        @JsonProperty("user_uuid")
        private UUID userUuid;
        @JsonProperty("user_fullname")
        private String fullName;
        @JsonProperty("user_email")
        private String email;
        @JsonProperty("role_name")
        private String roleName;
    }
}
