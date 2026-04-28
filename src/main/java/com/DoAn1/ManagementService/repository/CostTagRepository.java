package com.DoAn1.ManagementService.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.DoAn1.ManagementService.domain.table.CostTag;

@Repository
public interface CostTagRepository extends JpaRepository<CostTag, Long> {
    boolean existsByName(String name);
}
