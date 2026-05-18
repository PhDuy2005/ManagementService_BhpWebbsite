package com.DoAn1.ManagementService.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateGradeDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateGradeDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResGradeDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResGradeListDTO;
import com.DoAn1.ManagementService.domain.table.Grade;
import com.DoAn1.ManagementService.domain.table.enums.StudentStatus;
import com.DoAn1.ManagementService.repository.GradeRepository;
import com.DoAn1.ManagementService.repository.PeriodRepository;
import com.DoAn1.ManagementService.repository.StudentRepository;
import com.DoAn1.ManagementService.util.error.IdInvalidException;

@Service
public class GradeService {
    private final GradeRepository gradeRepository;
    private final StudentRepository studentRepository;
    private final PeriodRepository periodRepository;

    public GradeService(GradeRepository gradeRepository, StudentRepository studentRepository,
            PeriodRepository periodRepository) {
        this.gradeRepository = gradeRepository;
        this.studentRepository = studentRepository;
        this.periodRepository = periodRepository;
    }

    private ResGradeDTO convertToDTO(Grade grade) {
        return convertToDTO(grade, LocalDate.now());
    }

    private ResGradeDTO convertToDTO(Grade grade, LocalDate today) {
        if (grade == null) {
            return null;
        }

        return ResGradeDTO.builder()
                .id(grade.getId())
                .name(grade.getName())
                .studentsInPeriodCount(periodRepository.countDistinctStudentsInActivePeriodByGradeId(grade.getId(), today))
                .build();
    }

    @Transactional
    public ResGradeDTO createGrade(ReqCreateGradeDTO request) {
        if (gradeRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("Grade with name '" + request.getName() + "' already exists");
        }

        Grade grade = Grade.builder()
                .name(request.getName())
                .build();

        return convertToDTO(gradeRepository.save(grade));
    }

    @Transactional(readOnly = true)
    public ResGradeListDTO fetchAllGrades() {
        LocalDate today = LocalDate.now();
        List<ResGradeDTO> grades = gradeRepository.findAll().stream()
                .map(grade -> convertToDTO(grade, today))
                .toList();

        return ResGradeListDTO.builder()
                .totalActiveStudents(studentRepository.countByStudentStatus(StudentStatus.ACTIVE))
                .grades(grades)
                .build();
    }

    @Transactional(readOnly = true)
    public ResGradeDTO fetchGradeById(Long id) {
        Grade grade = gradeRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Grade with id " + id + " does not exist"));
        return convertToDTO(grade);
    }

    @Transactional
    public ResGradeDTO updateGrade(Long id, ReqUpdateGradeDTO request) {
        Grade grade = gradeRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Grade with id " + id + " does not exist"));

        if (!request.getName().equals(grade.getName()) && gradeRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("Grade with name '" + request.getName() + "' already exists");
        }

        grade.setName(request.getName());
        return convertToDTO(gradeRepository.save(grade));
    }

    @Transactional
    public void deleteGrade(Long id) {
        Grade grade = gradeRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Grade with id " + id + " does not exist"));

        if (grade.getStudents() != null && !grade.getStudents().isEmpty()) {
            throw new IllegalArgumentException("Cannot delete grade with id " + id + " because students are assigned");
        }

        gradeRepository.delete(grade);
    }
}
