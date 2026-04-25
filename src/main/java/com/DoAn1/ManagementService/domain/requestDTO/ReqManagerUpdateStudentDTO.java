package com.DoAn1.ManagementService.domain.requestDTO;

import java.math.BigDecimal;
import java.util.Set;

import com.DoAn1.ManagementService.domain.table.enums.StudentStatus;

import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReqManagerUpdateStudentDTO {
    private String studentId;
    private String fullName;
    private String phoneNumber;
    private String parentName;
    private String parentNumber;
    private String fbLink;

    @Email(message = "Email khong hop le")
    private String email;

    private String school;
    private String className;
    private StudentStatus studentStatus;
    private Integer schoolYear;
    private Set<Long> gradeIds;
}
