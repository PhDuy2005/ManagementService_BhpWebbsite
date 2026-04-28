package com.DoAn1.ManagementService.domain.table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.DoAn1.ManagementService.domain.table.enums.CostPaidStatus;
import com.DoAn1.ManagementService.util.SecurityUtil;
import com.DoAn1.ManagementService.util.UuidV7Generator;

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
@Table(name = "costs")
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cost {
    @Id
    @EqualsAndHashCode.Include
    @Column(name = "cost_uuid", columnDefinition = "BINARY(16)")
    private UUID id;

    @Column(name = "cost_name", nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "paid_by_user_uuid", nullable = false)
    private User paidByUser;

    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "cost_paid_status", nullable = false)
    private CostPaidStatus paidStatus;

    @Column(name = "debt", nullable = false, precision = 15, scale = 2)
    private BigDecimal debt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "confirmed_by_user_uuid")
    private User confirmedByUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cost_tag_id")
    private CostTag tag;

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
