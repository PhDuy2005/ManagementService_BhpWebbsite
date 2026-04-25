package com.DoAn1.ManagementService.domain.requestDTO;

import jakarta.validation.constraints.Email;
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
public class ReqCreateUserDTO {
    @NotBlank(message = "Khong duoc de trong ho ten")
    private String fullName;

    private String phoneNumber;

    private String fbLink;

    @NotBlank(message = "Khong duoc de trong email")
    @Email(message = "Email khong hop le")
    private String email;

    @NotBlank(message = "Khong duoc de trong mat khau")
    private String password;

    @NotNull(message = "Role khong duoc de trong")
    private Long roleId;
}
