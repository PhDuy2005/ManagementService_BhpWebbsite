package com.DoAn1.ManagementService.domain.requestDTO;

import java.util.Set;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReqStudentRegisterDTO {
    @NotBlank(message = "Khong duoc de trong ho ten hoc sinh")
    private String fullName;

    @NotBlank(message = "Khong duoc de trong so dien thoai hoc sinh")
    private String phoneNumber;

    private String parentName;

    @NotBlank(message = "Khong duoc de trong so dien thoai phu huynh")
    private String parentNumber;

    private String fbLink;

    @NotBlank(message = "Khong duoc de trong email")
    @Email(message = "Email khong hop le")
    private String email;

    private String school;

    private String className;

    @NotNull(message = "Khong duoc de trong nam hoc")
    private Integer schoolYear;

    @NotEmpty(message = "Khong duoc de trong khoi")
    private Set<Long> gradeIds;
}
