package com.DoAn1.ManagementService.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.math.BigDecimal;
import java.math.BigInteger;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.DoAn1.ManagementService.domain.requestDTO.ReqManagerCreateStudentDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqManagerUpdateStudentDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqStudentRegisterDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResGradeDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResultPaginationDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResStudentDTO;
import com.DoAn1.ManagementService.domain.table.Grade;
import com.DoAn1.ManagementService.domain.table.Student;
import com.DoAn1.ManagementService.domain.table.ThamSo;
import com.DoAn1.ManagementService.domain.table.User;
import com.DoAn1.ManagementService.domain.table.enums.StudentStatus;
import com.DoAn1.ManagementService.repository.GradeRepository;
import com.DoAn1.ManagementService.repository.RoleRepository;
import com.DoAn1.ManagementService.repository.StudentRepository;
import com.DoAn1.ManagementService.repository.ThamSoRepository;
import com.DoAn1.ManagementService.repository.UserRepository;
import com.DoAn1.ManagementService.util.error.IdInvalidException;

@Service
public class StudentService {
    private static final String STUDENT_ROLE_NAME = "STUDENT";

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final GradeRepository gradeRepository;
    private final ThamSoRepository thamSoRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(StudentRepository studentRepository, UserRepository userRepository,
            RoleRepository roleRepository, GradeRepository gradeRepository, ThamSoRepository thamSoRepository,
            PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.gradeRepository = gradeRepository;
        this.thamSoRepository = thamSoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private ResStudentDTO convertToDTO(Student student) {
        if (student == null) {
            return null;
        }

        Set<ResGradeDTO> grades = new HashSet<>();
        if (student.getGrades() != null) {
            grades = student.getGrades().stream()
                    .map(grade -> ResGradeDTO.builder()
                            .id(grade.getId())
                            .name(grade.getName())
                            .build())
                    .collect(Collectors.toSet());
        }

        return ResStudentDTO.builder()
                .userUuid(student.getId())
                .studentId(student.getStudentId())
                .fullName(student.getUser().getFullName())
                .phoneNumber(student.getUser().getPhoneNumber())
                .parentName(student.getParentName())
                .parentNumber(student.getParentNumber())
                .fbLink(student.getUser().getFbLink())
                .email(student.getUser().getEmail())
                .school(student.getSchool())
                .className(student.getClassName())
                .studentStatus(student.getStudentStatus())
                .studentFirstEnrollDate(student.getStudentFirstEnrollDate())
                .schoolYear(student.getSchoolYear())
                .debt(student.getDebt())
                .grades(grades)
                .createdAt(student.getCreatedAt())
                .updatedAt(student.getUpdatedAt())
                .createdBy(student.getCreatedBy())
                .updatedBy(student.getUpdatedBy())
                .build();
    }

    private Set<Grade> resolveGrades(Set<Long> gradeIds) {
        List<Grade> grades = gradeRepository.findAllById(gradeIds);
        if (grades.size() != gradeIds.size()) {
            throw new IdInvalidException("Mot hoac nhieu grade khong ton tai");
        }
        return new HashSet<>(grades);
    }

    private String buildSidCounterKey(Set<Grade> grades, Integer schoolYear) {
        String firstGradeName = grades.stream()
                .map(Grade::getName)
                .sorted()
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Student phai co it nhat 1 grade"));
        return firstGradeName + "-" + schoolYear + "-SID";
    }

    private BigInteger parseSidValue(String sidValue) {
        try {
            return new BigInteger(sidValue);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("SID phai la chuoi so hop le");
        }
    }

    private String buildSidCounterKey(Grade grade, Integer schoolYear) {
        return grade.getName() + "-" + schoolYear + "-SID";
    }

    private void updateSidCounterIfNeeded(String studentId, Grade grade, Integer schoolYear) {
        if (studentId == null || studentId.isBlank() || grade == null || schoolYear == null) {
            return;
        }

        BigInteger studentSidValue = parseSidValue(studentId);
        String key = buildSidCounterKey(grade, schoolYear);
        ThamSo thamSo = thamSoRepository.findById(key)
                .orElse(ThamSo.builder()
                        .configKey(key)
                        .configValue(studentId)
                        .build());

        if (thamSo.getConfigValue() == null || thamSo.getConfigValue().isBlank()) {
            thamSo.setConfigValue(studentId);
            thamSoRepository.save(thamSo);
            return;
        }

        BigInteger currentSidValue = parseSidValue(thamSo.getConfigValue());
        if (studentSidValue.compareTo(currentSidValue) > 0) {
            thamSo.setConfigValue(studentId);
            thamSoRepository.save(thamSo);
        }
    }

    private void updateSidCountersIfNeeded(String studentId, Set<Grade> grades, Integer schoolYear) {
        if (studentId == null || studentId.isBlank() || grades == null || grades.isEmpty() || schoolYear == null) {
            return;
        }

        for (Grade grade : grades) {
            updateSidCounterIfNeeded(studentId, grade, schoolYear);
        }
    }

    @Transactional
    public void updateSidCounterForStudentPeriodIfNeeded(UUID userUuid, Grade grade, Integer schoolYear) {
        Student student = studentRepository.findById(userUuid)
                .orElseThrow(() -> new IdInvalidException("Student with user_uuid " + userUuid + " does not exist"));
        updateSidCounterIfNeeded(student.getStudentId(), grade, schoolYear);
    }

    @Transactional
    public void initializeFirstEnrollDateIfAbsent(UUID userUuid, java.time.LocalDate firstEnrollDate) {
        Student student = studentRepository.findById(userUuid)
                .orElseThrow(() -> new IdInvalidException("Student with user_uuid " + userUuid + " does not exist"));
        if (student.getStudentFirstEnrollDate() == null) {
            student.setStudentFirstEnrollDate(firstEnrollDate);
            studentRepository.save(student);
        }
    }

    @Transactional
    public void updateStudentDebt(UUID userUuid, BigDecimal totalDebt) {
        Student student = studentRepository.findById(userUuid)
                .orElseThrow(() -> new IdInvalidException("Student with user_uuid " + userUuid + " does not exist"));
        student.setDebt(totalDebt);
        studentRepository.save(student);
    }

    private void validateStudentIdUniqueness(String studentId, Integer schoolYear, UUID currentUserUuid) {
        if (studentId == null || studentId.isBlank() || schoolYear == null) {
            return;
        }

        studentRepository.findByStudentIdAndSchoolYear(studentId, schoolYear)
                .ifPresent(existingStudent -> {
                    if (currentUserUuid == null || !existingStudent.getId().equals(currentUserUuid)) {
                        throw new IllegalArgumentException(
                                "Student with studentId '" + studentId + "' and schoolYear '" + schoolYear
                                        + "' already exists");
                    }
                });
    }

    private User buildStudentUser(String fullName, String phoneNumber, String fbLink, String email) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("User with email '" + email + "' already exists");
        }

        var studentRole = roleRepository.findByName(STUDENT_ROLE_NAME);
        if (studentRole == null) {
            throw new IdInvalidException("Role with name '" + STUDENT_ROLE_NAME + "' does not exist");
        }

        return User.builder()
                .fullName(fullName)
                .phoneNumber(phoneNumber)
                .fbLink(fbLink)
                .email(email)
                .password(passwordEncoder.encode(phoneNumber))
                .role(studentRole)
                .build();
    }

    @Transactional
    public ResStudentDTO registerStudent(ReqStudentRegisterDTO request) {
        User user = buildStudentUser(request.getFullName(), request.getPhoneNumber(), request.getFbLink(),
                request.getEmail());
        User savedUser = userRepository.save(user);

        Student student = Student.builder()
                .user(savedUser)
                .studentId(null)
                .parentName(request.getParentName())
                .parentNumber(request.getParentNumber())
                .school(request.getSchool())
                .className(request.getClassName())
                .studentStatus(StudentStatus.WAITING)
                .studentFirstEnrollDate(null)
                .schoolYear(request.getSchoolYear())
                .debt(null)
                .grades(resolveGrades(request.getGradeIds()))
                .build();

        return convertToDTO(studentRepository.save(student));
    }

    @Transactional
    public ResStudentDTO createStudentByManager(ReqManagerCreateStudentDTO request) {
        validateStudentIdUniqueness(request.getStudentId(), request.getSchoolYear(), null);

        User user = buildStudentUser(request.getFullName(), request.getPhoneNumber(), request.getFbLink(),
                request.getEmail());
        User savedUser = userRepository.save(user);

        Student student = Student.builder()
                .user(savedUser)
                .studentId(request.getStudentId())
                .parentName(request.getParentName())
                .parentNumber(request.getParentNumber())
                .school(request.getSchool())
                .className(request.getClassName())
                .studentStatus(request.getStudentStatus())
                .studentFirstEnrollDate(null)
                .schoolYear(request.getSchoolYear())
                .debt(null)
                .grades(resolveGrades(request.getGradeIds()))
                .build();
        Student savedStudent = studentRepository.save(student);
        updateSidCountersIfNeeded(savedStudent.getStudentId(), savedStudent.getGrades(), savedStudent.getSchoolYear());
        return convertToDTO(savedStudent);
    }

    @Transactional(readOnly = true)
    public ResStudentDTO fetchStudentByUuid(UUID userUuid) {
        Student student = studentRepository.findById(userUuid)
                .orElseThrow(() -> new IdInvalidException("Student with user_uuid " + userUuid + " does not exist"));
        return convertToDTO(student);
    }

    @Transactional(readOnly = true)
    public ResStudentDTO fetchStudentByStudentIdAndSchoolYear(String studentId, Integer schoolYear) {
        Student student = studentRepository.findByStudentIdAndSchoolYear(studentId, schoolYear)
                .orElseThrow(() -> new IdInvalidException(
                        "Student with studentId " + studentId + " and schoolYear " + schoolYear + " does not exist"));
        return convertToDTO(student);
    }

    @Transactional(readOnly = true)
    public ResultPaginationDTO fetchStudentsByStatus(StudentStatus studentStatus, Integer schoolYear, Pageable pageable) {
        Specification<Student> spec = (root, query, cb) -> {
            var predicates = cb.conjunction();
            predicates = cb.and(predicates, cb.equal(root.get("studentStatus"), studentStatus));
            if (schoolYear != null) {
                predicates = cb.and(predicates, cb.equal(root.get("schoolYear"), schoolYear));
            }
            return predicates;
        };

        Page<Student> pageStudents = studentRepository.findAll(spec, pageable);
        ResultPaginationDTO rs = new ResultPaginationDTO();
        ResultPaginationDTO.Meta meta = new ResultPaginationDTO.Meta();

        meta.setPage(pageable.getPageNumber() + 1);
        meta.setPageSize(pageable.getPageSize());
        meta.setTotalPages(pageStudents.getTotalPages());
        meta.setTotalItems(pageStudents.getTotalElements());

        rs.setMeta(meta);
        rs.setResult(pageStudents.getContent().stream()
                .map(this::convertToDTO)
                .toList());

        return rs;
    }

    @Transactional
    public ResStudentDTO updateStudentByUuid(UUID userUuid, ReqManagerUpdateStudentDTO request) {
        Student student = studentRepository.findById(userUuid)
                .orElseThrow(() -> new IdInvalidException("Student with user_uuid " + userUuid + " does not exist"));
        return updateStudent(student, request);
    }

    @Transactional
    public ResStudentDTO updateStudentByStudentIdAndSchoolYear(String studentId, Integer schoolYear,
            ReqManagerUpdateStudentDTO request) {
        Student student = studentRepository.findByStudentIdAndSchoolYear(studentId, schoolYear)
                .orElseThrow(() -> new IdInvalidException(
                        "Student with studentId " + studentId + " and schoolYear " + schoolYear + " does not exist"));
        return updateStudent(student, request);
    }

    private ResStudentDTO updateStudent(Student student, ReqManagerUpdateStudentDTO request) {
        Integer nextSchoolYear = request.getSchoolYear() != null ? request.getSchoolYear() : student.getSchoolYear();
        String nextStudentId = request.getStudentId() != null ? request.getStudentId() : student.getStudentId();
        validateStudentIdUniqueness(nextStudentId, nextSchoolYear, student.getId());

        User user = student.getUser();
        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }
        if (request.getPhoneNumber() != null) {
            user.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getFbLink() != null) {
            user.setFbLink(request.getFbLink());
        }
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new IllegalArgumentException("User with email '" + request.getEmail() + "' already exists");
            }
            user.setEmail(request.getEmail());
        }

        if (request.getStudentId() != null) {
            student.setStudentId(request.getStudentId());
        }
        if (request.getParentName() != null) {
            student.setParentName(request.getParentName());
        }
        if (request.getParentNumber() != null) {
            student.setParentNumber(request.getParentNumber());
        }
        if (request.getSchool() != null) {
            student.setSchool(request.getSchool());
        }
        if (request.getClassName() != null) {
            student.setClassName(request.getClassName());
        }
        if (request.getStudentStatus() != null) {
            student.setStudentStatus(request.getStudentStatus());
        }
        if (request.getSchoolYear() != null) {
            student.setSchoolYear(request.getSchoolYear());
        }
        if (request.getGradeIds() != null) {
            student.setGrades(resolveGrades(request.getGradeIds()));
        }

        userRepository.save(user);
        Student savedStudent = studentRepository.save(student);
        updateSidCountersIfNeeded(savedStudent.getStudentId(), savedStudent.getGrades(), savedStudent.getSchoolYear());
        return convertToDTO(savedStudent);
    }
}
