package com.DoAn1.ManagementService.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.DoAn1.ManagementService.domain.table.EmployeeRATemplate;

@Repository
public interface EmployeeRATemplateRepository extends JpaRepository<EmployeeRATemplate, UUID> {
    Optional<EmployeeRATemplate> findByTimetableTemplateId(UUID timetableTemplateId);

    boolean existsByTimetableTemplateId(UUID timetableTemplateId);
}
