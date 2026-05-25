package com.DoAn1.ManagementService.repository;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.DoAn1.ManagementService.domain.table.Student;
import com.DoAn1.ManagementService.domain.table.enums.StudentStatus;

@Repository
public interface StudentRepository extends JpaRepository<Student, UUID>, JpaSpecificationExecutor<Student> {
    Optional<Student> findByStudentIdAndSchoolYear(String studentId, Integer schoolYear);

    List<Student> findByStudentIdInAndSchoolYear(List<String> studentIds, Integer schoolYear);

    boolean existsByStudentIdAndSchoolYear(String studentId, Integer schoolYear);

    List<Student> findAllByStudentStatus(StudentStatus studentStatus);

    long countByStudentStatus(StudentStatus studentStatus);
}
