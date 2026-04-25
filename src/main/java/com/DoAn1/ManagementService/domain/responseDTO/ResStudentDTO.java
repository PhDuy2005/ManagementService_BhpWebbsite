package com.DoAn1.ManagementService.domain.responseDTO;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import com.DoAn1.ManagementService.domain.table.enums.StudentStatus;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResStudentDTO {
    @JsonProperty("user_uuid")
    private UUID userUuid;

    @JsonProperty("student_id")
    private String studentId;

    @JsonProperty("user_fullname")
    private String fullName;

    @JsonProperty("user_phone_number")
    private String phoneNumber;

    @JsonProperty("parent_name")
    private String parentName;

    @JsonProperty("parent_number")
    private String parentNumber;

    @JsonProperty("fb_link")
    private String fbLink;

    @JsonProperty("user_email")
    private String email;

    @JsonProperty("school")
    private String school;

    @JsonProperty("student_class")
    private String className;

    @JsonProperty("student_status")
    private StudentStatus studentStatus;

    @JsonProperty("student_first_enroll_date")
    private LocalDate studentFirstEnrollDate;

    @JsonProperty("school_year")
    private Integer schoolYear;

    @JsonProperty("debt")
    private BigDecimal debt;

    @JsonProperty("grades")
    private Set<ResGradeDTO> grades;

    @JsonProperty("created_at")
    private Instant createdAt;

    @JsonProperty("updated_at")
    private Instant updatedAt;

    @JsonProperty("created_by")
    private String createdBy;

    @JsonProperty("updated_by")
    private String updatedBy;
}
