package com.DoAn1.ManagementService.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.DoAn1.ManagementService.domain.table.Student;
import com.DoAn1.ManagementService.domain.table.User;
import com.DoAn1.ManagementService.repository.StudentRepository;

class StudentResolverGrpcApplicationServiceTest {

    @Test
    void resolveStudentsRemovesLeadingZerosBeforeLookup() {
        StudentRepository studentRepository = mock(StudentRepository.class);
        StudentResolverGrpcApplicationService service = new StudentResolverGrpcApplicationService(studentRepository);
        UUID userUuid = UUID.randomUUID();
        Student student = Student.builder()
                .id(userUuid)
                .studentId("10001")
                .user(User.builder()
                        .id(userUuid)
                        .fullName("Nguyen Van A")
                        .build())
                .build();

        when(studentRepository.findByStudentIdInAndSchoolYear(List.of("10001"), 2027))
                .thenReturn(List.of(student));

        var result = service.resolveStudents(2027, List.of("00010001"));

        verify(studentRepository).findByStudentIdInAndSchoolYear(List.of("10001"), 2027);
        assertThat(result.unresolvedStudentIds()).isEmpty();
        assertThat(result.students()).hasSize(1);
        assertThat(result.students().get(0).userUuid()).isEqualTo(userUuid);
        assertThat(result.students().get(0).studentId()).isEqualTo("10001");
        assertThat(result.students().get(0).fullName()).isEqualTo("Nguyen Van A");
    }
}
