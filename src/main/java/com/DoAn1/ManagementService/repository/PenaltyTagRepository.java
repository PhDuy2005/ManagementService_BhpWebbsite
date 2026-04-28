package com.DoAn1.ManagementService.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.DoAn1.ManagementService.domain.table.PenaltyTag;

@Repository
public interface PenaltyTagRepository extends JpaRepository<PenaltyTag, Long> {
    boolean existsByName(String name);
}
