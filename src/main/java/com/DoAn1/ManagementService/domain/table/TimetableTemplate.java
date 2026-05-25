package com.DoAn1.ManagementService.domain.table;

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
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "timetable_templates")
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimetableTemplate {
    @Id
    @EqualsAndHashCode.Include
    @Column(name = "timetable_template_uuid", columnDefinition = "BINARY(16)")
    private UUID id;

    @Column(name = "timetable_template_name", nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grade_id", nullable = false)
    @JsonIgnoreProperties({ "periodSettings", "periods", "students", "timetableTemplates" })
    private Grade grade;

    @Column(name = "school_year", nullable = false)
    private Integer schoolYear;

    @Column(name = "apply_from", nullable = false)
    private LocalDate applyFrom;

    @Column(name = "active", nullable = false)
    private Boolean active;

    @OneToMany(mappedBy = "timetableTemplate", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnoreProperties("timetableTemplate")
    private List<TimetableTemplateItem> items;

    @OneToMany(mappedBy = "timetableTemplate", fetch = FetchType.LAZY)
    @JsonIgnoreProperties("timetableTemplate")
    private List<Period> periods;

    @OneToOne(mappedBy = "timetableTemplate", fetch = FetchType.LAZY)
    @JsonIgnoreProperties({ "timetableTemplate", "items" })
    private EmployeeRATemplate employeeRATemplate;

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
        if (active == null) {
            active = true;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
        updatedBy = SecurityUtil.getCurrentUserLogin().orElse("system");
    }
}
