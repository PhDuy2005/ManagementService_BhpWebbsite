package com.DoAn1.ManagementService.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.math.BigDecimal;
import java.math.BigInteger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private static final Logger log = LoggerFactory.getLogger(StudentService.class);

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final GradeRepository gradeRepository;
    private final ThamSoRepository thamSoRepository;
    private final PasswordEncoder passwordEncoder;
    private final StudentRegistrationEmailService studentRegistrationEmailService;

    public StudentService(StudentRepository studentRepository, UserRepository userRepository,
            RoleRepository roleRepository, GradeRepository gradeRepository, ThamSoRepository thamSoRepository,
            PasswordEncoder passwordEncoder, StudentRegistrationEmailService studentRegistrationEmailService) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.gradeRepository = gradeRepository;
        this.thamSoRepository = thamSoRepository;
        this.passwordEncoder = passwordEncoder;
        this.studentRegistrationEmailService = studentRegistrationEmailService;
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
        log.debug(">>> Resolving grades: gradeIds={}", gradeIds);
        List<Grade> grades = gradeRepository.findAllById(gradeIds);
        if (grades.size() != gradeIds.size()) {
            log.warn(">>> Resolve grades failed because one or more gradeIds do not exist: gradeIds={}", gradeIds);
            throw new IdInvalidException("Mot hoac nhieu grade khong ton tai");
        }
        return new HashSet<>(grades);
    }

    private BigInteger parseSidValue(String sidValue) {
        try {
            return new BigInteger(sidValue);
        } catch (NumberFormatException exception) {
            log.warn(">>> Invalid SID format detected: sid={}", sidValue);
            throw new IllegalArgumentException("SID phai la chuoi so hop le");
        }
    }

    private String normalizeStudentIdForLookup(String studentId) {
        if (studentId == null) {
            return null;
        }
        return studentId.trim().replaceFirst("^0+(?!$)", "");
    }

    private String buildSidCounterKey(Grade grade, Integer schoolYear) {
        return grade.getName() + "-" + schoolYear + "-SID";
    }

    private void updateSidCounterIfNeeded(String studentId, Grade grade, Integer schoolYear) {
        if (studentId == null || studentId.isBlank() || grade == null || schoolYear == null) {
            log.debug(">>> Skipping SID counter update because required data is missing: studentId={}, gradeId={}, schoolYear={}",
                    studentId, grade != null ? grade.getId() : null, schoolYear);
            return;
        }

        BigInteger studentSidValue = parseSidValue(studentId);
        String key = buildSidCounterKey(grade, schoolYear);
        log.debug(">>> Evaluating SID counter update: key={}, studentId={}", key, studentId);
        var existingThamSo = thamSoRepository.findById(key);
        if (existingThamSo.isEmpty()) {
            ThamSo thamSo = ThamSo.builder()
                    .configKey(key)
                    .configValue(studentId)
                    .build();
            thamSoRepository.save(thamSo);
            log.info(">>> SID counter created: key={}, value={}", key, studentId);
            return;
        }

        ThamSo thamSo = existingThamSo.get();

        if (thamSo.getConfigValue() == null || thamSo.getConfigValue().isBlank()) {
            thamSo.setConfigValue(studentId);
            thamSoRepository.save(thamSo);
            log.info(">>> SID counter initialized: key={}, value={}", key, studentId);
            return;
        }

        BigInteger currentSidValue = parseSidValue(thamSo.getConfigValue());
        if (studentSidValue.compareTo(currentSidValue) > 0) {
            thamSo.setConfigValue(studentId);
            thamSoRepository.save(thamSo);
            log.info(">>> SID counter updated: key={}, oldValue={}, newValue={}", key, currentSidValue, studentSidValue);
            return;
        }
        log.debug(">>> SID counter not updated because studentId is not greater: key={}, currentValue={}, candidateValue={}",
                key, currentSidValue, studentSidValue);
    }

    private void updateSidCountersIfNeeded(String studentId, Set<Grade> grades, Integer schoolYear) {
        if (studentId == null || studentId.isBlank() || grades == null || grades.isEmpty() || schoolYear == null) {
            log.debug(">>> Skipping bulk SID counter update because required data is missing: studentId={}, gradeCount={}, schoolYear={}",
                    studentId, grades != null ? grades.size() : 0, schoolYear);
            return;
        }

        log.debug(">>> Updating SID counters for student across grades: studentId={}, gradeCount={}, schoolYear={}",
                studentId, grades.size(), schoolYear);
        for (Grade grade : grades) {
            updateSidCounterIfNeeded(studentId, grade, schoolYear);
        }
    }

    @Transactional
    public void updateSidCounterForStudentPeriodIfNeeded(UUID userUuid, Grade grade, Integer schoolYear) {
        log.debug(">>> Updating SID counter from period flow: userUuid={}, gradeId={}, schoolYear={}", userUuid,
                grade != null ? grade.getId() : null, schoolYear);
        Student student = studentRepository.findById(userUuid)
                .orElseThrow(() -> new IdInvalidException("Student with user_uuid " + userUuid + " does not exist"));
        updateSidCounterIfNeeded(student.getStudentId(), grade, schoolYear);
    }

    @Transactional
    public void initializeFirstEnrollDateIfAbsent(UUID userUuid, java.time.LocalDate firstEnrollDate) {
        log.debug(">>> Initializing first enroll date if absent: userUuid={}, firstEnrollDate={}", userUuid,
                firstEnrollDate);
        Student student = studentRepository.findById(userUuid)
                .orElseThrow(() -> new IdInvalidException("Student with user_uuid " + userUuid + " does not exist"));
        if (student.getStudentFirstEnrollDate() == null) {
            student.setStudentFirstEnrollDate(firstEnrollDate);
            studentRepository.save(student);
            log.info(">>> Student first enroll date initialized: userUuid={}, firstEnrollDate={}", userUuid,
                    firstEnrollDate);
        }
    }

    @Transactional
    public void updateStudentDebt(UUID userUuid, BigDecimal totalDebt) {
        log.debug(">>> Updating student debt: userUuid={}, totalDebt={}", userUuid, totalDebt);
        Student student = studentRepository.findById(userUuid)
                .orElseThrow(() -> new IdInvalidException("Student with user_uuid " + userUuid + " does not exist"));
        student.setDebt(totalDebt);
        studentRepository.save(student);
        log.info(">>> Student debt updated: userUuid={}, totalDebt={}", userUuid, totalDebt);
    }

    private void validateStudentIdUniqueness(String studentId, Integer schoolYear, UUID currentUserUuid) {
        if (studentId == null || studentId.isBlank() || schoolYear == null) {
            return;
        }

        studentRepository.findByStudentIdAndSchoolYear(studentId, schoolYear)
                .ifPresent(existingStudent -> {
                    if (currentUserUuid == null || !existingStudent.getId().equals(currentUserUuid)) {
                        log.warn(">>> Student ID uniqueness validation failed: studentId={}, schoolYear={}", studentId,
                                schoolYear);
                        throw new IllegalArgumentException(
                                "Student with studentId '" + studentId + "' and schoolYear '" + schoolYear
                                        + "' already exists");
                    }
                });
    }

    private User buildStudentUser(String fullName, String phoneNumber, String fbLink, String email) {
        if (userRepository.existsByEmail(email)) {
            log.warn(">>> Build student user rejected because email already exists: email={}", email);
            throw new IllegalArgumentException("User with email '" + email + "' already exists");
        }

        var studentRole = roleRepository.findByName(STUDENT_ROLE_NAME);
        if (studentRole == null) {
            log.warn(">>> Build student user failed because STUDENT role does not exist");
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
        log.info(">>> Registering student: email={}, schoolYear={}", request.getEmail(), request.getSchoolYear());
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

        Student savedStudent = studentRepository.save(student);
        log.info(">>> Student registered successfully: userUuid={}, email={}", savedStudent.getId(),
                savedStudent.getUser().getEmail());
        ResStudentDTO response = convertToDTO(savedStudent);
        studentRegistrationEmailService.sendRegistrationConfirmation(response);
        return response;
    }

    @Transactional
    public ResStudentDTO createStudentByManager(ReqManagerCreateStudentDTO request) {
        log.info(">>> Creating student by manager: email={}, studentId={}, schoolYear={}", request.getEmail(),
                request.getStudentId(), request.getSchoolYear());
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
        log.debug(">>> Triggering SID counter update after manager created student: userUuid={}, studentId={}, schoolYear={}",
                savedStudent.getId(), savedStudent.getStudentId(), savedStudent.getSchoolYear());
        updateSidCountersIfNeeded(savedStudent.getStudentId(), savedStudent.getGrades(), savedStudent.getSchoolYear());
        log.info(">>> Student created by manager successfully: userUuid={}, studentId={}", savedStudent.getId(),
                savedStudent.getStudentId());
        return convertToDTO(savedStudent);
    }

    @Transactional(readOnly = true)
    public ResStudentDTO fetchStudentByUuid(UUID userUuid) {
        log.debug(">>> Fetching student by userUuid={}", userUuid);
        Student student = studentRepository.findById(userUuid)
                .orElseThrow(() -> new IdInvalidException("Student with user_uuid " + userUuid + " does not exist"));
        return convertToDTO(student);
    }

    @Transactional(readOnly = true)
    public ResStudentDTO fetchStudentByStudentIdAndSchoolYear(String studentId, Integer schoolYear) {
        String normalizedStudentId = normalizeStudentIdForLookup(studentId);
        log.debug(">>> Fetching student by studentId={}, normalizedStudentId={}, schoolYear={}", studentId,
                normalizedStudentId, schoolYear);
        Student student = studentRepository.findByStudentIdAndSchoolYear(normalizedStudentId, schoolYear)
                .orElseThrow(() -> new IdInvalidException(
                        "Student with studentId " + studentId + " and schoolYear " + schoolYear + " does not exist"));
        return convertToDTO(student);
    }

    @Transactional(readOnly = true)
    public ResultPaginationDTO fetchStudentsByStatus(StudentStatus studentStatus, Integer schoolYear, Pageable pageable) {
        log.debug(">>> Fetching students by status: studentStatus={}, schoolYear={}, page={}, size={}", studentStatus,
                schoolYear, pageable.getPageNumber() + 1, pageable.getPageSize());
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

        log.debug(">>> Fetched students by status successfully: totalItems={}", meta.getTotalItems());

        return rs;
    }

    @Transactional
    public ResStudentDTO updateStudentByUuid(UUID userUuid, ReqManagerUpdateStudentDTO request) {
        log.info(">>> Updating student by userUuid={}", userUuid);
        Student student = studentRepository.findById(userUuid)
                .orElseThrow(() -> new IdInvalidException("Student with user_uuid " + userUuid + " does not exist"));
        return updateStudent(student, request);
    }

    @Transactional
    public ResStudentDTO updateStudentByStudentIdAndSchoolYear(String studentId, Integer schoolYear,
            ReqManagerUpdateStudentDTO request) {
        String normalizedStudentId = normalizeStudentIdForLookup(studentId);
        log.info(">>> Updating student by studentId={}, normalizedStudentId={}, schoolYear={}", studentId,
                normalizedStudentId, schoolYear);
        Student student = studentRepository.findByStudentIdAndSchoolYear(normalizedStudentId, schoolYear)
                .orElseThrow(() -> new IdInvalidException(
                        "Student with studentId " + studentId + " and schoolYear " + schoolYear + " does not exist"));
        return updateStudent(student, request);
    }

    private ResStudentDTO updateStudent(Student student, ReqManagerUpdateStudentDTO request) {
        log.debug(">>> Applying student update: userUuid={}", student.getId());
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
                log.warn(">>> Student update rejected because email already exists: userUuid={}, email={}",
                        student.getId(), request.getEmail());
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
        log.debug(">>> Triggering SID counter update after student update: userUuid={}, studentId={}, schoolYear={}",
                savedStudent.getId(), savedStudent.getStudentId(), savedStudent.getSchoolYear());
        updateSidCountersIfNeeded(savedStudent.getStudentId(), savedStudent.getGrades(), savedStudent.getSchoolYear());
        log.info(">>> Student updated successfully: userUuid={}, studentId={}", savedStudent.getId(),
                savedStudent.getStudentId());
        return convertToDTO(savedStudent);
    }
}
