package com.DoAn1.ManagementService.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.DoAn1.ManagementService.domain.table.PeriodSettingLessonType;

@Repository
public interface PeriodSettingLessonTypeRepository extends JpaRepository<PeriodSettingLessonType, UUID> {
}
