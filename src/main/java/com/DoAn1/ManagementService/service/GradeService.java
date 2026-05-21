package com.DoAn1.ManagementService.service;

import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private static final Logger log = LoggerFactory.getLogger(GradeService.class);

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
        log.info(">>> Creating grade: name={}", request.getName());
        if (gradeRepository.existsByName(request.getName())) {
            log.warn(">>> Create grade rejected because name already exists: name={}", request.getName());
            throw new IllegalArgumentException("Grade with name '" + request.getName() + "' already exists");
        }

        Grade grade = Grade.builder()
                .name(request.getName())
                .build();

        Grade savedGrade = gradeRepository.save(grade);
        log.info(">>> Grade created successfully: gradeId={}, name={}", savedGrade.getId(), savedGrade.getName());
        return convertToDTO(savedGrade);
    }

    @Transactional(readOnly = true)
    public ResGradeListDTO fetchAllGrades() {
        log.debug(">>> Fetching all grades with aggregate statistics");
        LocalDate today = LocalDate.now();
        List<ResGradeDTO> grades = gradeRepository.findAll().stream()
                .map(grade -> convertToDTO(grade, today))
                .toList();

        ResGradeListDTO result = ResGradeListDTO.builder()
                .totalActiveStudents(studentRepository.countByStudentStatus(StudentStatus.ACTIVE))
                .grades(grades)
                .build();
        log.debug(">>> Fetched all grades successfully: totalGrades={}, totalActiveStudents={}", grades.size(),
                result.getTotalActiveStudents());
        return result;
    }

    @Transactional(readOnly = true)
    public ResGradeDTO fetchGradeById(Long id) {
        log.debug(">>> Fetching grade by id={}", id);
        Grade grade = gradeRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Grade with id " + id + " does not exist"));
        return convertToDTO(grade);
    }

    @Transactional
    public ResGradeDTO updateGrade(Long id, ReqUpdateGradeDTO request) {
        log.info(">>> Updating grade: gradeId={}, newName={}", id, request.getName());
        Grade grade = gradeRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Grade with id " + id + " does not exist"));

        if (!request.getName().equals(grade.getName()) && gradeRepository.existsByName(request.getName())) {
            log.warn(">>> Update grade rejected because name already exists: gradeId={}, name={}", id,
                    request.getName());
            throw new IllegalArgumentException("Grade with name '" + request.getName() + "' already exists");
        }

        grade.setName(request.getName());
        Grade savedGrade = gradeRepository.save(grade);
        log.info(">>> Grade updated successfully: gradeId={}, name={}", savedGrade.getId(), savedGrade.getName());
        return convertToDTO(savedGrade);
    }

    @Transactional
    public void deleteGrade(Long id) {
        log.info(">>> Deleting grade: gradeId={}", id);
        Grade grade = gradeRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Grade with id " + id + " does not exist"));

        if (grade.getStudents() != null && !grade.getStudents().isEmpty()) {
            log.warn(">>> Delete grade rejected because students are assigned: gradeId={}", id);
            throw new IllegalArgumentException("Cannot delete grade with id " + id + " because students are assigned");
        }

        gradeRepository.delete(grade);
        log.info(">>> Grade deleted successfully: gradeId={}, name={}", grade.getId(), grade.getName());
    }
}
