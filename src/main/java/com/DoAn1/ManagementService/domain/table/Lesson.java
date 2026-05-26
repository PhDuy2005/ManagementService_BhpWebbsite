package com.DoAn1.ManagementService.domain.table;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import com.DoAn1.ManagementService.domain.enumeration.LessonStatus;
import com.DoAn1.ManagementService.util.SecurityUtil;
import com.DoAn1.ManagementService.util.UuidV7Generator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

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
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "lessons", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "week_uuid", "lesson_type_uuid", "lesson_date", "lesson_start_time",
                "grade_id" })
})
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Lesson {
    @Id
    @EqualsAndHashCode.Include
    @Column(name = "lesson_uuid", columnDefinition = "BINARY(16)")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "week_uuid", nullable = false)
    @JsonIgnoreProperties({})
    private StudyWeek studyWeek;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lesson_type_uuid", nullable = false)
    @JsonIgnoreProperties({})
    private LessonType lessonType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grade_id", nullable = false)
    @JsonIgnoreProperties({ "students", "periodSettings", "periods", "timetableTemplates" })
    private Grade grade;

    @Column(name = "lesson_date", nullable = false)
    private LocalDate lessonDate;

    @Column(name = "lesson_start_time", nullable = false)
    private LocalTime lessonStartTime;

    @Column(name = "real_lesson_length", nullable = false)
    private Integer realLessonLength;

    @Enumerated(EnumType.STRING)
    @Column(name = "manual_lesson_status")
    private LessonStatus manualLessonStatus;

    @OneToMany(mappedBy = "lesson", fetch = FetchType.LAZY)
    @JsonIgnoreProperties("lesson")
    private List<LessonEmployeeAssignment> employeeAssignments;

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
