package com.DoAn1.ManagementService.domain.requestDTO;

import java.util.UUID;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReqUpdateUserDTO {
    @NotNull(message = "User id khong duoc de trong")
    private UUID id;

    private String fullName;

    private String phoneNumber;

    private String fbLink;

    @Email(message = "Email khong hop le")
    private String email;

    private String password;

    private Long roleId;
}
