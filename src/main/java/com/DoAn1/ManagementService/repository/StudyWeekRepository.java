package com.DoAn1.ManagementService.repository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.DoAn1.ManagementService.domain.table.StudyWeek;

@Repository
public interface StudyWeekRepository extends JpaRepository<StudyWeek, UUID>, JpaSpecificationExecutor<StudyWeek> {
    boolean existsByWeekNumberAndSchoolYear(Integer weekNumber, Integer schoolYear);

    Optional<StudyWeek> findByWeekNumberAndSchoolYear(Integer weekNumber, Integer schoolYear);

    Optional<StudyWeek> findFirstByStartDateLessThanEqualAndEndDateGreaterThanEqualOrderByStartDateDescWeekNumberDesc(
            LocalDate startDate, LocalDate endDate);

    @Query("select max(sw.weekNumber) from StudyWeek sw where sw.schoolYear = :schoolYear")
    Integer findMaxWeekNumberBySchoolYear(@Param("schoolYear") Integer schoolYear);
}
