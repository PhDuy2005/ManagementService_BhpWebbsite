package com.DoAn1.ManagementService.service;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.DoAn1.ManagementService.domain.table.Period;
import com.DoAn1.ManagementService.domain.table.Student;
import com.DoAn1.ManagementService.repository.PeriodRepository;
import com.DoAn1.ManagementService.repository.StudentRepository;
import com.DoAn1.ManagementService.util.error.IdInvalidException;

@Service
public class MaterialAccessService {
    private final StudentRepository studentRepository;
    private final PeriodRepository periodRepository;

    public MaterialAccessService(StudentRepository studentRepository, PeriodRepository periodRepository) {
        this.studentRepository = studentRepository;
        this.periodRepository = periodRepository;
    }

    public record StudentMaterialAccess(Student student, LocalDate accessStartDate, LocalDate accessEndDate,
            Set<Long> gradeIds) {
    }

    @Transactional(readOnly = true)
    public StudentMaterialAccess resolveStudentMaterialAccess(UUID userUuid) {
        Student student = studentRepository.findById(userUuid)
                .orElseThrow(() -> new IdInvalidException("Student with user_uuid " + userUuid + " does not exist"));

        if (student.getStudentFirstEnrollDate() == null) {
            throw new IllegalArgumentException("Hoc sinh chua co first enrollment date de truy cap hoc lieu");
        }

        LocalDate accessEndDate = periodRepository.findByStudentId(userUuid).stream()
                .map(Period::getEstimateExpireDate)
                .max(LocalDate::compareTo)
                .orElseThrow(() -> new IllegalArgumentException("Hoc sinh chua co period de truy cap hoc lieu"));

        Set<Long> gradeIds = student.getGrades().stream()
                .map(grade -> grade.getId())
                .collect(Collectors.toSet());

        return new StudentMaterialAccess(student, student.getStudentFirstEnrollDate(), accessEndDate, gradeIds);
    }
}
