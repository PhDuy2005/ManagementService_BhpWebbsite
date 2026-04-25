package com.DoAn1.ManagementService.domain.table;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.DoAn1.ManagementService.util.SecurityUtil;
import com.DoAn1.ManagementService.util.UuidV7Generator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "period_settings")
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PeriodSetting {
    @Id
    @EqualsAndHashCode.Include
    @Column(name = "uuid_period_setting", columnDefinition = "BINARY(16)")
    private UUID id;

    @Column(name = "period_setting_name", nullable = false)
    private String name;

    @Column(name = "number_of_week", nullable = false)
    private Integer numberOfWeek;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grade_id", nullable = false)
    @JsonIgnoreProperties({ "periodSettings", "periods", "students" })
    private Grade grade;

    @Column(name = "apply_from", nullable = false)
    private LocalDate applyFrom;

    @Column(name = "school_year", nullable = false)
    private Integer schoolYear;

    @Column(name = "tuition", nullable = false, precision = 15, scale = 2)
    private BigDecimal tuition;

    @OneToMany(mappedBy = "periodSetting", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnoreProperties("periodSetting")
    private List<PeriodSettingLessonType> lessonTypeConfigs;

    @OneToMany(mappedBy = "periodSetting", fetch = FetchType.LAZY)
    @JsonIgnoreProperties("periodSetting")
    private List<Period> periods;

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
