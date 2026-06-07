package com.DoAn1.ManagementService.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    @Query("""
            select distinct lesson.grade.id
            from Lesson lesson
            where lesson.studyWeek.id = :studyWeekId
              and exists (
                    select attendance.id
                    from Attendance attendance
                    where attendance.lesson.id = lesson.id
              )
              and exists (
                    select recordAttendance.id
                    from RecordAttendance recordAttendance
                    where recordAttendance.lesson.id = lesson.id
              )
            """)
    Set<Long> findHeldLessonGradeIdsByStudyWeekId(@Param("studyWeekId") UUID studyWeekId);

    void deleteByStudyWeekId(UUID studyWeekId);
}
