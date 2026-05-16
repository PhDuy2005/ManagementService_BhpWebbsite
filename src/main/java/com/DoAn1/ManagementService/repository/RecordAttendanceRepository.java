package com.DoAn1.ManagementService.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.DoAn1.ManagementService.domain.table.RecordAttendance;

@Repository
public interface RecordAttendanceRepository extends JpaRepository<RecordAttendance, UUID> {
    Optional<RecordAttendance> findByUserIdAndLessonId(UUID userId, UUID lessonId);

    boolean existsByLessonId(UUID lessonId);

    List<RecordAttendance> findByUserIdAndLessonStudyWeekSchoolYear(UUID userId, Integer schoolYear);

    List<RecordAttendance> findByLessonStudyWeekSchoolYear(Integer schoolYear);
}
