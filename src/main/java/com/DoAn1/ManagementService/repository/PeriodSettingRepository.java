package com.DoAn1.ManagementService.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.DoAn1.ManagementService.domain.table.PeriodSetting;

@Repository
public interface PeriodSettingRepository extends JpaRepository<PeriodSetting, UUID>, JpaSpecificationExecutor<PeriodSetting> {
}
