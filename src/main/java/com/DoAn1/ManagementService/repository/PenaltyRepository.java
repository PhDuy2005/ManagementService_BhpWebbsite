package com.DoAn1.ManagementService.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.DoAn1.ManagementService.domain.table.Penalty;

@Repository
public interface PenaltyRepository extends JpaRepository<Penalty, UUID> {
}
