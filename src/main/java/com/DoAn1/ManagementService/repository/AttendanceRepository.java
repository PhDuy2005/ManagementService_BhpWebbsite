package com.DoAn1.ManagementService.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.DoAn1.ManagementService.domain.table.Attendance;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, UUID> {
    boolean existsByStudentIdAndLessonId(UUID studentId, UUID lessonId);

    boolean existsByLessonId(UUID lessonId);

    long countByLessonId(UUID lessonId);

    Optional<Attendance> findByStudentIdAndLessonId(UUID studentId, UUID lessonId);

    List<Attendance> findByStudentIdAndLessonStudyWeekSchoolYear(UUID studentId, Integer schoolYear);

    List<Attendance> findByLessonStudyWeekSchoolYear(Integer schoolYear);

    @Query("""
            select a from Attendance a
            where a.student.id = :studentId
              and a.lesson.studyWeek.id = :studyWeekId
              and a.lesson.lessonType.id = :lessonTypeId
              and (
                    a.lesson.lessonDate < :lessonDate
                    or (a.lesson.lessonDate = :lessonDate and a.lesson.lessonStartTime < :lessonStartTime)
              )
              and (:excludeAttendanceId is null or a.id <> :excludeAttendanceId)
            order by a.lesson.lessonDate desc, a.lesson.lessonStartTime desc
            """)
    List<Attendance> findPreviousAttendancesInSameWeekAndLessonType(
            @Param("studentId") UUID studentId,
            @Param("studyWeekId") UUID studyWeekId,
            @Param("lessonTypeId") UUID lessonTypeId,
            @Param("lessonDate") LocalDate lessonDate,
            @Param("lessonStartTime") LocalTime lessonStartTime,
            @Param("excludeAttendanceId") UUID excludeAttendanceId,
            Pageable pageable);
}
