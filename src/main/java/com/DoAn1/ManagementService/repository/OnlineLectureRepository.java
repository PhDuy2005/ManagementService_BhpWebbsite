package com.DoAn1.ManagementService.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.DoAn1.ManagementService.domain.table.OnlineLecture;

@Repository
public interface OnlineLectureRepository extends JpaRepository<OnlineLecture, UUID> {
    List<OnlineLecture> findByGradeIdInAndValidFromLessThanEqualAndValidToGreaterThanEqualOrderByValidFromAsc(
            Set<Long> gradeIds,
            LocalDate accessEndDate,
            LocalDate accessStartDate);
}
