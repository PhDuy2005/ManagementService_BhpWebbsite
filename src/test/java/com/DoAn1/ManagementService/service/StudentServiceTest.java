package com.DoAn1.ManagementService.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.groups.Tuple.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.DoAn1.ManagementService.domain.requestDTO.ReqManagerCreateStudentDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqManagerUpdateStudentDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqStudentRegisterDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResGradeDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResStudentDTO;
import com.DoAn1.ManagementService.domain.table.Grade;
import com.DoAn1.ManagementService.domain.table.Role;
import com.DoAn1.ManagementService.domain.table.Student;
import com.DoAn1.ManagementService.domain.table.ThamSo;
import com.DoAn1.ManagementService.domain.table.User;
import com.DoAn1.ManagementService.domain.table.enums.StudentStatus;
import com.DoAn1.ManagementService.repository.GradeRepository;
import com.DoAn1.ManagementService.repository.RoleRepository;
import com.DoAn1.ManagementService.repository.StudentRepository;
import com.DoAn1.ManagementService.repository.ThamSoRepository;
import com.DoAn1.ManagementService.repository.UserRepository;

class StudentServiceTest {

    private StudentRepository studentRepository;
    private UserRepository userRepository;
    private RoleRepository roleRepository;
    private GradeRepository gradeRepository;
    private ThamSoRepository thamSoRepository;
    private PasswordEncoder passwordEncoder;
    private StudentRegistrationEmailService studentRegistrationEmailService;
    private StudentService studentService;

    @BeforeEach
    void setUp() {
        studentRepository = mock(StudentRepository.class);
        userRepository = mock(UserRepository.class);
        roleRepository = mock(RoleRepository.class);
        gradeRepository = mock(GradeRepository.class);
        thamSoRepository = mock(ThamSoRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        studentRegistrationEmailService = mock(StudentRegistrationEmailService.class);
        studentService = new StudentService(studentRepository, userRepository, roleRepository, gradeRepository,
                thamSoRepository, passwordEncoder, studentRegistrationEmailService);
    }

    @Test
    void registerStudentCreatesWaitingStudentWithEncodedPasswordAndResolvedGrades() {
        Grade grade10 = buildGrade(10L, "Grade 10");
        mockStudentRoleAndPersistence();
        when(gradeRepository.findAllById(Set.of(10L))).thenReturn(List.of(grade10));

        ReqStudentRegisterDTO request = ReqStudentRegisterDTO.builder()
                .fullName("Nguyen Van A")
                .phoneNumber("0900000001")
                .parentName("Nguyen Van B")
                .parentNumber("0900000002")
                .fbLink("https://facebook.com/student")
                .email("student@example.com")
                .school("High School")
                .className("10A1")
                .schoolYear(2027)
                .gradeIds(Set.of(10L))
                .build();

        ResStudentDTO result = studentService.registerStudent(request);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();
        assertThat(savedUser.getFullName()).isEqualTo("Nguyen Van A");
        assertThat(savedUser.getPassword()).isEqualTo("encoded-0900000001");
        assertThat(savedUser.getRole().getName()).isEqualTo("STUDENT");

        ArgumentCaptor<Student> studentCaptor = ArgumentCaptor.forClass(Student.class);
        verify(studentRepository).save(studentCaptor.capture());
        Student savedStudent = studentCaptor.getValue();
        assertThat(savedStudent.getStudentId()).isNull();
        assertThat(savedStudent.getStudentStatus()).isEqualTo(StudentStatus.WAITING);
        assertThat(savedStudent.getGrades()).containsExactly(grade10);

        assertThat(result.getFullName()).isEqualTo("Nguyen Van A");
        assertThat(result.getStudentStatus()).isEqualTo(StudentStatus.WAITING);
        assertThat(result.getGrades())
                .extracting(ResGradeDTO::getId, ResGradeDTO::getName)
                .containsExactly(tuple(10L, "Grade 10"));
        verify(studentRegistrationEmailService).sendRegistrationConfirmation(result);
    }

    @Test
    void createStudentByManagerCreatesMissingSidCounterAndUpdatesLowerCounterForEachGrade() {
        Grade grade10 = buildGrade(10L, "Grade 10");
        Grade grade11 = buildGrade(11L, "Grade 11");
        mockStudentRoleAndPersistence();
        when(studentRepository.findByStudentIdAndSchoolYear("00015", 2027)).thenReturn(Optional.empty());
        when(gradeRepository.findAllById(Set.of(10L, 11L))).thenReturn(List.of(grade10, grade11));
        when(thamSoRepository.findById("Grade 10-2027-SID")).thenReturn(Optional.empty());
        when(thamSoRepository.findById("Grade 11-2027-SID"))
                .thenReturn(Optional.of(ThamSo.builder()
                        .configKey("Grade 11-2027-SID")
                        .configValue("00007")
                        .build()));

        studentService.createStudentByManager(ReqManagerCreateStudentDTO.builder()
                .studentId("00015")
                .fullName("Tran Thi B")
                .phoneNumber("0900000003")
                .parentName("Tran Van C")
                .parentNumber("0900000004")
                .email("manager-created@example.com")
                .school("High School")
                .className("10A2")
                .studentStatus(StudentStatus.ACTIVE)
                .schoolYear(2027)
                .gradeIds(Set.of(10L, 11L))
                .build());

        ArgumentCaptor<ThamSo> thamSoCaptor = ArgumentCaptor.forClass(ThamSo.class);
        verify(thamSoRepository, times(2)).save(thamSoCaptor.capture());
        assertThat(thamSoCaptor.getAllValues())
                .extracting(ThamSo::getConfigKey, ThamSo::getConfigValue)
                .containsExactlyInAnyOrder(
                        tuple("Grade 10-2027-SID", "00015"),
                        tuple("Grade 11-2027-SID", "00015"));
    }

    @Test
    void updateSidCounterForStudentPeriodDoesNotOverwriteHigherExistingCounter() {
        UUID userUuid = UUID.randomUUID();
        Grade grade10 = buildGrade(10L, "Grade 10");
        Student student = Student.builder()
                .id(userUuid)
                .studentId("00009")
                .build();
        when(studentRepository.findById(userUuid)).thenReturn(Optional.of(student));
        when(thamSoRepository.findById("Grade 10-2027-SID"))
                .thenReturn(Optional.of(ThamSo.builder()
                        .configKey("Grade 10-2027-SID")
                        .configValue("00010")
                        .build()));

        studentService.updateSidCounterForStudentPeriodIfNeeded(userUuid, grade10, 2027);

        verify(thamSoRepository, never()).save(any(ThamSo.class));
    }

    @Test
    void fetchStudentByStudentIdAndSchoolYearNormalizesLeadingZerosAndWhitespace() {
        Student student = buildStudent(UUID.randomUUID(), "15", 2027, Set.of(buildGrade(10L, "Grade 10")));
        when(studentRepository.findByStudentIdAndSchoolYear("15", 2027)).thenReturn(Optional.of(student));

        ResStudentDTO result = studentService.fetchStudentByStudentIdAndSchoolYear(" 00015 ", 2027);

        verify(studentRepository).findByStudentIdAndSchoolYear("15", 2027);
        assertThat(result.getStudentId()).isEqualTo("15");
        assertThat(result.getEmail()).isEqualTo("student@example.com");
    }

    @Test
    void updateStudentByUuidRejectsDuplicateStudentIdFromAnotherStudent() {
        UUID currentStudentId = UUID.randomUUID();
        UUID otherStudentId = UUID.randomUUID();
        Student currentStudent = buildStudent(currentStudentId, "00001", 2027, Set.of(buildGrade(10L, "Grade 10")));
        Student otherStudent = Student.builder().id(otherStudentId).build();
        when(studentRepository.findById(currentStudentId)).thenReturn(Optional.of(currentStudent));
        when(studentRepository.findByStudentIdAndSchoolYear("00002", 2027)).thenReturn(Optional.of(otherStudent));

        ReqManagerUpdateStudentDTO request = ReqManagerUpdateStudentDTO.builder()
                .studentId("00002")
                .build();

        assertThatThrownBy(() -> studentService.updateStudentByUuid(currentStudentId, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already exists");
        verify(userRepository, never()).save(any(User.class));
        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    void initializeFirstEnrollDateIfAbsentSavesStudentOnce() {
        UUID userUuid = UUID.randomUUID();
        Student student = Student.builder()
                .id(userUuid)
                .studentFirstEnrollDate(null)
                .build();
        when(studentRepository.findById(userUuid)).thenReturn(Optional.of(student));

        studentService.initializeFirstEnrollDateIfAbsent(userUuid, LocalDate.of(2026, 6, 1));

        assertThat(student.getStudentFirstEnrollDate()).isEqualTo(LocalDate.of(2026, 6, 1));
        verify(studentRepository).save(student);
    }

    private void mockStudentRoleAndPersistence() {
        Role studentRole = Role.builder()
                .id(1L)
                .name("STUDENT")
                .active(true)
                .build();
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(roleRepository.findByName("STUDENT")).thenReturn(studentRole);
        when(passwordEncoder.encode(anyString())).thenAnswer(invocation -> "encoded-" + invocation.getArgument(0));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            if (user.getId() == null) {
                user.setId(UUID.randomUUID());
            }
            return user;
        });
        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> {
            Student student = invocation.getArgument(0);
            if (student.getId() == null && student.getUser() != null) {
                student.setId(student.getUser().getId());
            }
            return student;
        });
    }

    private Grade buildGrade(Long id, String name) {
        return Grade.builder()
                .id(id)
                .name(name)
                .build();
    }

    private Student buildStudent(UUID userUuid, String studentId, Integer schoolYear, Set<Grade> grades) {
        User user = User.builder()
                .id(userUuid)
                .fullName("Student Name")
                .phoneNumber("0900000000")
                .email("student@example.com")
                .build();
        return Student.builder()
                .id(userUuid)
                .user(user)
                .studentId(studentId)
                .parentName("Parent Name")
                .parentNumber("0900000005")
                .school("High School")
                .className("10A1")
                .studentStatus(StudentStatus.ACTIVE)
                .schoolYear(schoolYear)
                .grades(grades)
                .build();
    }
}
