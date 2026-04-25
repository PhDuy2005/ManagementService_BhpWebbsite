package com.DoAn1.ManagementService.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.DoAn1.ManagementService.domain.table.LessonType;

@Repository
public interface LessonTypeRepository extends JpaRepository<LessonType, UUID>, JpaSpecificationExecutor<LessonType> {
    boolean existsByName(String name);

    Optional<LessonType> findByName(String name);
}
