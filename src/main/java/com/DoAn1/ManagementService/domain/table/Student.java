package com.DoAn1.ManagementService.domain.table;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import com.DoAn1.ManagementService.domain.table.enums.StudentStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.DoAn1.ManagementService.util.SecurityUtil;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "students", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "student_id", "school_year" })
})
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student {
    @Id
    @EqualsAndHashCode.Include
    @Column(name = "user_uuid", columnDefinition = "BINARY(16)")
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_uuid")
    @JsonIgnore
    private User user;

    @Column(name = "student_id")
    private String studentId;

    @Column(name = "parent_name")
    private String parentName;

    @Column(name = "parent_number")
    private String parentNumber;

    @Column(name = "school")
    private String school;

    @Column(name = "student_class")
    private String className;

    @Enumerated(EnumType.STRING)
    @Column(name = "student_status", nullable = false)
    private StudentStatus studentStatus;

    @Column(name = "student_first_enroll_date")
    private LocalDate studentFirstEnrollDate;

    @Column(name = "school_year", nullable = false)
    private Integer schoolYear;

    @Column(name = "debt", precision = 15, scale = 2)
    private BigDecimal debt;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "student_grade", joinColumns = @JoinColumn(name = "user_uuid"), inverseJoinColumns = @JoinColumn(name = "grade_id"))
    private Set<Grade> grades;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        createdBy = SecurityUtil.getCurrentUserLogin().orElse("system");
        if (studentStatus == null) {
            studentStatus = StudentStatus.WAITING;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
        updatedBy = SecurityUtil.getCurrentUserLogin().orElse("system");
    }
}
