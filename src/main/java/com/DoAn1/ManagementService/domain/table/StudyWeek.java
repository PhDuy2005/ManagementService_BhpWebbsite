package com.DoAn1.ManagementService.domain.table;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.DoAn1.ManagementService.util.SecurityUtil;
import com.DoAn1.ManagementService.util.UuidV7Generator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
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
@Table(name = "study_weeks", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "week_number", "school_year" })
})
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudyWeek {
    @Id
    @EqualsAndHashCode.Include
    @Column(name = "week_uuid", columnDefinition = "BINARY(16)")
    private UUID id;

    @Column(name = "week_number", nullable = false)
    private Integer weekNumber;

    @Column(name = "school_year", nullable = false)
    private Integer schoolYear;

    @Column(name = "week_start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "week_end_date", nullable = false)
    private LocalDate endDate;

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
        if (id == null) {
            id = UuidV7Generator.generate();
        }
        createdAt = Instant.now();
        createdBy = SecurityUtil.getCurrentUserLogin().orElse("system");
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
        updatedBy = SecurityUtil.getCurrentUserLogin().orElse("system");
    }
}
