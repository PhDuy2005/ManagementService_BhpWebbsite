package com.DoAn1.ManagementService.domain.table;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.DoAn1.ManagementService.domain.table.enums.TuitionStatus;
import com.DoAn1.ManagementService.util.SecurityUtil;
import com.DoAn1.ManagementService.util.UuidV7Generator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "periods")
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Period {
    @Id
    @EqualsAndHashCode.Include
    @Column(name = "period_uuid", columnDefinition = "BINARY(16)")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_uuid", nullable = false)
    @JsonIgnoreProperties({ "user", "grades" })
    private Student student;

    @Column(name = "week_left", nullable = false)
    private Integer weekLeft;

    @Column(name = "number_of_week", nullable = false)
    private Integer numberOfWeek;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grade_id", nullable = false)
    @JsonIgnoreProperties({ "periodSettings", "periods", "students" })
    private Grade grade;

    @Column(name = "school_year", nullable = false)
    private Integer schoolYear;

    @Column(name = "tuition", nullable = false, precision = 15, scale = 2)
    private BigDecimal tuition;

    @Enumerated(EnumType.STRING)
    @Column(name = "tuition_status", nullable = false)
    private TuitionStatus tuitionStatus;

    @Column(name = "enroll_date", nullable = false)
    private LocalDate enrollDate;

    @Column(name = "estimate_expire_date", nullable = false)
    private LocalDate estimateExpireDate;

    @Column(name = "debt", nullable = false, precision = 15, scale = 2)
    private BigDecimal debt;

    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    @Column(name = "period_start_week", nullable = false)
    private Integer periodStartWeek;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uuid_period_setting")
    @JsonIgnoreProperties({ "lessonTypeConfigs", "periods" })
    private PeriodSetting periodSetting;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "timetable_template_uuid")
    @JsonIgnoreProperties({ "items", "periods" })
    private TimetableTemplate timetableTemplate;

    @Column(name = "is_editted_from_setting", nullable = false)
    private Boolean isEdittedFromSetting;

    @Column(name = "use_study_week_start_date", nullable = false)
    private Boolean useStudyWeekStartDate;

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
        if (isEdittedFromSetting == null) {
            isEdittedFromSetting = false;
        }
        if (useStudyWeekStartDate == null) {
            useStudyWeekStartDate = true;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
        updatedBy = SecurityUtil.getCurrentUserLogin().orElse("system");
    }
}
