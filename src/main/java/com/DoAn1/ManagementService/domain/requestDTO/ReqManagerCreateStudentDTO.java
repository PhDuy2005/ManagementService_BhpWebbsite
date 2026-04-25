package com.DoAn1.ManagementService.domain.requestDTO;

import java.math.BigDecimal;
import java.util.Set;

import com.DoAn1.ManagementService.domain.table.enums.StudentStatus;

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
public class ReqManagerCreateStudentDTO {
    private String studentId;

    @NotBlank(message = "Khong duoc de trong ho ten hoc sinh")
    private String fullName;

    @NotBlank(message = "Khong duoc de trong so dien thoai hoc sinh")
    private String phoneNumber;

    private String parentName;

    private String parentNumber;

    private String fbLink;

    @NotBlank(message = "Khong duoc de trong email")
    @Email(message = "Email khong hop le")
    private String email;

    private String school;

    private String className;

    @NotNull(message = "Khong duoc de trong trang thai hoc sinh")
    private StudentStatus studentStatus;

    @NotNull(message = "Khong duoc de trong nam hoc")
    private Integer schoolYear;

    @NotEmpty(message = "Khong duoc de trong khoi")
    private Set<Long> gradeIds;
}
