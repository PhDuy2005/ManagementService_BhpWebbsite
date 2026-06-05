package com.DoAn1.ManagementService.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.DoAn1.ManagementService.domain.table.Student;
import com.DoAn1.ManagementService.repository.StudentRepository;

@Service
public class StudentResolverGrpcApplicationService {
    private final StudentRepository studentRepository;

    public StudentResolverGrpcApplicationService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public ResolveStudentsResult resolveStudents(Integer schoolYear, List<String> studentIds) {
        List<String> normalizedStudentIds = normalizeStudentIds(studentIds);
        if (normalizedStudentIds.isEmpty()) {
            return new ResolveStudentsResult(List.of(), List.of());
        }

        List<Student> students = studentRepository.findByStudentIdInAndSchoolYear(
                buildStudentIdsForQuery(studentIds, normalizedStudentIds), schoolYear);
        Map<String, Student> studentsByStudentId = new LinkedHashMap<>();
        for (Student student : students) {
            studentsByStudentId.putIfAbsent(normalizeStudentId(student.getStudentId()), student);
        }

        List<ResolvedStudentResult> resolvedStudents = new ArrayList<>();
        List<String> unresolvedStudentIds = new ArrayList<>();
        for (String studentId : normalizedStudentIds) {
            Student student = studentsByStudentId.get(studentId);
            if (student == null) {
                unresolvedStudentIds.add(studentId);
                continue;
            }
            resolvedStudents.add(new ResolvedStudentResult(
                    student.getId(),
                    studentId,
                    student.getUser().getFullName()));
        }

        return new ResolveStudentsResult(resolvedStudents, unresolvedStudentIds);
    }

    private List<String> normalizeStudentIds(List<String> studentIds) {
        if (studentIds == null || studentIds.isEmpty()) {
            return List.of();
        }

        Set<String> uniqueIds = new LinkedHashSet<>();
        for (String studentId : studentIds) {
            if (studentId == null) {
                continue;
            }

            String normalized = normalizeStudentId(studentId);
            if (!normalized.isEmpty()) {
                uniqueIds.add(normalized);
            }
        }
        return new ArrayList<>(uniqueIds);
    }

    private List<String> buildStudentIdsForQuery(List<String> studentIds, List<String> normalizedStudentIds) {
        Set<String> queryIds = new LinkedHashSet<>(normalizedStudentIds);
        for (String studentId : studentIds) {
            if (studentId == null) {
                continue;
            }

            String trimmed = studentId.trim();
            if (!trimmed.isEmpty()) {
                queryIds.add(trimmed);
            }
        }
        return new ArrayList<>(queryIds);
    }

    private String normalizeStudentId(String studentId) {
        if (studentId == null) {
            return "";
        }
        String normalized = studentId.trim();
        return normalized.replaceFirst("^0+(?!$)", "");
    }

    public record ResolveStudentsResult(List<ResolvedStudentResult> students, List<String> unresolvedStudentIds) {
    }

    public record ResolvedStudentResult(UUID userUuid, String studentId, String fullName) {
    }
}
