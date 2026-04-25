package com.DoAn1.ManagementService.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.DoAn1.ManagementService.domain.table.ThamSo;

@Repository
public interface ThamSoRepository extends JpaRepository<ThamSo, String> {
}
