package com.DoAn1.ManagementService.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.DoAn1.ManagementService.domain.table.Lesson;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, UUID> {
    boolean existsByStudyWeekIdAndLessonTypeIdAndLessonDateAndLessonStartTimeAndGradeId(
            UUID studyWeekId,
            UUID lessonTypeId,
            LocalDate lessonDate,
            LocalTime lessonStartTime,
            Long gradeId);

    Optional<Lesson> findByStudyWeekIdAndLessonTypeIdAndLessonDateAndLessonStartTimeAndGradeId(
            UUID studyWeekId,
            UUID lessonTypeId,
            LocalDate lessonDate,
            LocalTime lessonStartTime,
            Long gradeId);

    List<Lesson> findByStudyWeekId(UUID studyWeekId);

    void deleteByStudyWeekId(UUID studyWeekId);
}
