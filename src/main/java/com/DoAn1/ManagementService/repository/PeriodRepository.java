package com.DoAn1.ManagementService.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.DoAn1.ManagementService.domain.table.Period;

@Repository
public interface PeriodRepository extends JpaRepository<Period, UUID>, JpaSpecificationExecutor<Period> {
    long countByPeriodSettingId(UUID periodSettingId);
    long countByTimetableTemplateId(UUID timetableTemplateId);
    List<Period> findByStudentIdAndSchoolYear(UUID studentId, Integer schoolYear);
    List<Period> findByStudentId(UUID studentId);

    @Query("""
            select p
            from Period p
            where p.schoolYear = :schoolYear
              and p.weekLeft > 0
              and p.periodStartWeek <= :weekNumber
              and :weekNumber < (p.periodStartWeek + p.numberOfWeek)
            """)
    List<Period> findActivePeriodsForWeek(@Param("schoolYear") Integer schoolYear,
            @Param("weekNumber") Integer weekNumber);

    @Query("select coalesce(sum(p.debt), 0) from Period p where p.student.id = :studentId")
    BigDecimal sumDebtByStudentId(@Param("studentId") UUID studentId);

    @Query("""
            select count(distinct p.student.id)
            from Period p
            where p.grade.id = :gradeId
              and p.enrollDate <= :today
              and p.estimateExpireDate >= :today
            """)
    long countDistinctStudentsInActivePeriodByGradeId(@Param("gradeId") Long gradeId, @Param("today") LocalDate today);
}
