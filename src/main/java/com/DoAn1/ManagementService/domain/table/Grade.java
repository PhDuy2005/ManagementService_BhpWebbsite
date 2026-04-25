package com.DoAn1.ManagementService.domain.table;

import java.time.Instant;
import java.util.Set;

import com.DoAn1.ManagementService.util.SecurityUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.FetchType;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "grades")
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Grade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @Column(name = "grade_id")
    private Long id;

    @Column(name = "grade_name", nullable = false, unique = true)
    private String name;

    @ManyToMany(mappedBy = "grades", fetch = FetchType.LAZY)
    @JsonIgnoreProperties("grades")
    private Set<Student> students;

    @OneToMany(mappedBy = "grade", fetch = FetchType.LAZY)
    @JsonIgnoreProperties("grade")
    private Set<PeriodSetting> periodSettings;

    @OneToMany(mappedBy = "grade", fetch = FetchType.LAZY)
    @JsonIgnoreProperties("grade")
    private Set<Period> periods;

    @OneToMany(mappedBy = "grade", fetch = FetchType.LAZY)
    @JsonIgnoreProperties("grade")
    private Set<TimetableTemplate> timetableTemplates;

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
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
        updatedBy = SecurityUtil.getCurrentUserLogin().orElse("system");
    }
}
