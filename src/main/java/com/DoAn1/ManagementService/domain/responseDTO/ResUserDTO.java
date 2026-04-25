package com.DoAn1.ManagementService.domain.responseDTO;

import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResUserDTO {
    private UUID id;

    @JsonProperty("user_fullname")
    private String fullName;

    @JsonProperty("user_phone_number")
    private String phoneNumber;

    @JsonProperty("fb_link")
    private String fbLink;

    @JsonProperty("user_email")
    private String email;

    @JsonProperty("role")
    private ResRoleDTO role;

    @JsonProperty("created_at")
    private Instant createdAt;

    @JsonProperty("updated_at")
    private Instant updatedAt;

    @JsonProperty("created_by")
    private String createdBy;

    @JsonProperty("updated_by")
    private String updatedBy;
}
