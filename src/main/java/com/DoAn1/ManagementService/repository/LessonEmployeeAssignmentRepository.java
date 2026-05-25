package com.DoAn1.ManagementService.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.DoAn1.ManagementService.domain.table.LessonEmployeeAssignment;

@Repository
public interface LessonEmployeeAssignmentRepository extends JpaRepository<LessonEmployeeAssignment, UUID> {
    boolean existsByLessonIdAndUserId(UUID lessonId, UUID userId);

    List<LessonEmployeeAssignment> findByLessonId(UUID lessonId);

    void deleteByLessonId(UUID lessonId);

    void deleteByLessonStudyWeekId(UUID studyWeekId);
}
