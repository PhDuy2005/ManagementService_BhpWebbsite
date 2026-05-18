package com.DoAn1.ManagementService.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.DoAn1.ManagementService.domain.table.TimetableTemplate;

@Repository
public interface TimetableTemplateRepository extends JpaRepository<TimetableTemplate, UUID>, JpaSpecificationExecutor<TimetableTemplate> {
    List<TimetableTemplate> findBySchoolYearAndActiveTrueAndApplyFromLessThanEqual(Integer schoolYear, LocalDate applyFrom);

    java.util.Optional<TimetableTemplate> findFirstByGradeIdAndActiveTrueAndApplyFromLessThanEqualOrderByApplyFromDescSchoolYearDesc(
            Long gradeId, LocalDate applyFrom);

    java.util.Optional<TimetableTemplate> findFirstByGradeNameIgnoreCaseAndActiveTrueAndApplyFromLessThanEqualOrderByApplyFromDescSchoolYearDesc(
            String gradeName, LocalDate applyFrom);
}
