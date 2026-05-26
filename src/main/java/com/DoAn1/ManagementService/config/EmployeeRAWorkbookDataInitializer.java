package com.DoAn1.ManagementService.config;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateEmployeeRATemplateDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateUserDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqEmployeeRATemplateItemDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateEmployeeRATemplateDTO;
import com.DoAn1.ManagementService.domain.table.EmployeeRATemplate;
import com.DoAn1.ManagementService.domain.table.LessonType;
import com.DoAn1.ManagementService.domain.table.Role;
import com.DoAn1.ManagementService.domain.table.TimetableTemplate;
import com.DoAn1.ManagementService.domain.table.TimetableTemplateItem;
import com.DoAn1.ManagementService.domain.table.User;
import com.DoAn1.ManagementService.repository.EmployeeRATemplateRepository;
import com.DoAn1.ManagementService.repository.LessonTypeRepository;
import com.DoAn1.ManagementService.repository.RoleRepository;
import com.DoAn1.ManagementService.repository.TimetableTemplateRepository;
import com.DoAn1.ManagementService.repository.UserRepository;
import com.DoAn1.ManagementService.service.EmployeeRATemplateService;
import com.DoAn1.ManagementService.service.UserService;
import com.DoAn1.ManagementService.util.error.IdInvalidException;

@Component
@ConditionalOnProperty(name = "app.init.employee-ra.enabled", havingValue = "true")
public class EmployeeRAWorkbookDataInitializer implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(EmployeeRAWorkbookDataInitializer.class);
    private static final String TEMPLATE_SUFFIX = "-EMPLOYEE-RA";

    private final UserService userService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final TimetableTemplateRepository timetableTemplateRepository;
    private final LessonTypeRepository lessonTypeRepository;
    private final EmployeeRATemplateRepository employeeRATemplateRepository;
    private final EmployeeRATemplateService employeeRATemplateService;

    public EmployeeRAWorkbookDataInitializer(UserService userService, UserRepository userRepository,
            RoleRepository roleRepository, TimetableTemplateRepository timetableTemplateRepository,
            LessonTypeRepository lessonTypeRepository, EmployeeRATemplateRepository employeeRATemplateRepository,
            EmployeeRATemplateService employeeRATemplateService) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.timetableTemplateRepository = timetableTemplateRepository;
        this.lessonTypeRepository = lessonTypeRepository;
        this.employeeRATemplateRepository = employeeRATemplateRepository;
        this.employeeRATemplateService = employeeRATemplateService;
    }

    private record EmployeeSeed(String fullName, String email, String phoneNumber, String roleName, String fbLink) {
    }

    private record AssignmentSeed(String gradeName, String lessonTypeName, DayOfWeek dayOfWeek, LocalTime startTime,
            String employeeFullName) {
    }

    private static final List<EmployeeSeed> EMPLOYEE_SEEDS = List.of(
            new EmployeeSeed("Đặng Minh Tuấn", "tuan@gmail.com", "0123456789", "TA", null),
            new EmployeeSeed("Tôn Ngọc Minh Quân", "quan@gmail.com", "0123456790", "MANAGER", null),
            new EmployeeSeed("Nguyễn Ngọc Hữu Ân", "huuan@gmail.com", "0123456791", "TA", null),
            new EmployeeSeed("Tạ Gia Khang", "khang@gmail.com", "0123456792", "TA", null),
            new EmployeeSeed("Lê Trần Hoàng Ngân", "ngan@gmail.com", "0123456793", "TA", null),
            new EmployeeSeed("Nguyễn Thiện Nhân", "nhan@gmail.com", "0123456794", "TA", null),
            new EmployeeSeed("Phạm Trần Khánh Duy", "kduy1706@gmail.com", "0123456795", "TA", null),
            new EmployeeSeed("Nguyễn Anh Tú", "tu@gmail.com", "0123456796", "TA", null),
            new EmployeeSeed("Nguyễn Ý Nhi", "nhi@gmail.com", "0123456797", "TA", null),
            new EmployeeSeed("Phạm Hoàng Thảo Uyên", "uyen@gmail.com", "0123456798", "TA", null),
            new EmployeeSeed("Võ Lê Trí Tín", "tin@gmail.com", "0123456799", "TA", null),
            new EmployeeSeed("Nguyễn Phi Thường", "thuong@gmail.com", "0123456800", "TA", null),
            new EmployeeSeed("Nguyễn Hữu Chí", "chi@gmail.com", "0123456801", "TA", null),
            new EmployeeSeed("Nguyễn Nhật Khang", "khang.nguyen@gmail.com", "0123456802", "TA", null),
            new EmployeeSeed("Đỗ Gia Hưng", "hung@gmail.com", "0123456803", "TA", null),
            new EmployeeSeed("Nguyễn Quỳnh Mai", "mai@gmail.com", "0123456804", "TA", null),
            new EmployeeSeed("Nguyễn Bảo Ân", "baoan@gmail.com", "0123456805", "TA", null),
            new EmployeeSeed("Nguyễn Vân Anh", "vananh@gmail.com", "0123456806", "TA", null),
            new EmployeeSeed("Nguyễn Trâm", "tram@gmail.com", "0123456807", "MANAGER", null),
            new EmployeeSeed("Nguyễn Hạ", "ha@gmail.com", "0123456808", "MANAGER", null),
            new EmployeeSeed("Đỗ Hữu Nhân", "nhan.do@gmail.com", "0123456809", "TEACHER", null));

    private static final List<AssignmentSeed> ASSIGNMENT_SEEDS = List.of(
            new AssignmentSeed("K12", "Đại số 12", DayOfWeek.SUNDAY, LocalTime.of(7, 15), "Phạm Trần Khánh Duy"),
            new AssignmentSeed("K12", "Đại số 12", DayOfWeek.SUNDAY, LocalTime.of(7, 15), "Nguyễn Ý Nhi"),
            new AssignmentSeed("K12", "Đại số 12", DayOfWeek.SUNDAY, LocalTime.of(7, 15), "Nguyễn Phi Thường"),
            new AssignmentSeed("K12", "Đại số 12", DayOfWeek.SUNDAY, LocalTime.of(7, 15), "Nguyễn Quỳnh Mai"),
            new AssignmentSeed("K12", "Đại số 12", DayOfWeek.MONDAY, LocalTime.of(17, 45), "Nguyễn Thiện Nhân"),
            new AssignmentSeed("K12", "Đại số 12", DayOfWeek.MONDAY, LocalTime.of(17, 45), "Nguyễn Hữu Chí"),
            new AssignmentSeed("K12", "Đại số 12", DayOfWeek.MONDAY, LocalTime.of(17, 45), "Nguyễn Nhật Khang"),
            new AssignmentSeed("K12", "Đại số 12", DayOfWeek.MONDAY, LocalTime.of(17, 45), "Tôn Ngọc Minh Quân"),
            new AssignmentSeed("K12", "Đại số 12", DayOfWeek.TUESDAY, LocalTime.of(17, 45), "Tôn Ngọc Minh Quân"),
            new AssignmentSeed("K12", "Đại số 12", DayOfWeek.TUESDAY, LocalTime.of(17, 45), "Nguyễn Anh Tú"),
            new AssignmentSeed("K12", "Đại số 12", DayOfWeek.TUESDAY, LocalTime.of(17, 45), "Phạm Hoàng Thảo Uyên"),
            new AssignmentSeed("K12", "Đại số 12", DayOfWeek.TUESDAY, LocalTime.of(17, 45), "Đỗ Gia Hưng"),
            new AssignmentSeed("K12", "Đại số 12", DayOfWeek.WEDNESDAY, LocalTime.of(14, 0), "Nguyễn Ý Nhi"),
            new AssignmentSeed("K12", "Đại số 12", DayOfWeek.WEDNESDAY, LocalTime.of(14, 0), "Nguyễn Anh Tú"),
            new AssignmentSeed("K12", "Đại số 12", DayOfWeek.WEDNESDAY, LocalTime.of(14, 0), "Nguyễn Ngọc Hữu Ân"),
            new AssignmentSeed("K10", "Đại số", DayOfWeek.WEDNESDAY, LocalTime.of(17, 45), "Nguyễn Thiện Nhân"),
            new AssignmentSeed("K10", "Đại số", DayOfWeek.WEDNESDAY, LocalTime.of(17, 45), "Nguyễn Ngọc Hữu Ân"),
            new AssignmentSeed("K10", "Đại số", DayOfWeek.WEDNESDAY, LocalTime.of(17, 45), "Lê Trần Hoàng Ngân"),
            new AssignmentSeed("K10", "Đại số", DayOfWeek.WEDNESDAY, LocalTime.of(17, 45), "Nguyễn Bảo Ân"),
            new AssignmentSeed("K11", "Đại số", DayOfWeek.WEDNESDAY, LocalTime.of(19, 30), "Nguyễn Nhật Khang"),
            new AssignmentSeed("K11", "Đại số", DayOfWeek.WEDNESDAY, LocalTime.of(19, 30), "Tạ Gia Khang"),
            new AssignmentSeed("K11", "Đại số", DayOfWeek.WEDNESDAY, LocalTime.of(19, 30), "Nguyễn Vân Anh"),
            new AssignmentSeed("K12", "Hình học", DayOfWeek.THURSDAY, LocalTime.of(15, 30), "Nguyễn Ngọc Hữu Ân"),
            new AssignmentSeed("K12", "Hình học", DayOfWeek.THURSDAY, LocalTime.of(15, 30), "Đặng Minh Tuấn"),
            new AssignmentSeed("K12", "Hình học", DayOfWeek.THURSDAY, LocalTime.of(15, 30), "Nguyễn Hữu Chí"),
            new AssignmentSeed("K11", "Đại số", DayOfWeek.THURSDAY, LocalTime.of(17, 45), "Đặng Minh Tuấn"),
            new AssignmentSeed("K11", "Đại số", DayOfWeek.THURSDAY, LocalTime.of(17, 45), "Nguyễn Hữu Chí"),
            new AssignmentSeed("K11", "Đại số", DayOfWeek.THURSDAY, LocalTime.of(17, 45), "Võ Lê Trí Tín"),
            new AssignmentSeed("K11", "Đại số", DayOfWeek.THURSDAY, LocalTime.of(17, 45), "Đỗ Gia Hưng"),
            new AssignmentSeed("K12", "Hình học", DayOfWeek.THURSDAY, LocalTime.of(19, 30), "Phạm Hoàng Thảo Uyên"),
            new AssignmentSeed("K12", "Hình học", DayOfWeek.THURSDAY, LocalTime.of(19, 30), "Phạm Trần Khánh Duy"),
            new AssignmentSeed("K12", "Hình học", DayOfWeek.THURSDAY, LocalTime.of(19, 30), "Đỗ Gia Hưng"),
            new AssignmentSeed("K12", "Hình học", DayOfWeek.THURSDAY, LocalTime.of(19, 30), "Nguyễn Nhật Khang"),
            new AssignmentSeed("K12", "Hình học", DayOfWeek.FRIDAY, LocalTime.of(17, 45), "Nguyễn Ý Nhi"),
            new AssignmentSeed("K12", "Hình học", DayOfWeek.FRIDAY, LocalTime.of(17, 45), "Phạm Hoàng Thảo Uyên"),
            new AssignmentSeed("K12", "Hình học", DayOfWeek.FRIDAY, LocalTime.of(17, 45), "Võ Lê Trí Tín"),
            new AssignmentSeed("K12", "Hình học", DayOfWeek.FRIDAY, LocalTime.of(17, 45), "Nguyễn Thiện Nhân"),
            new AssignmentSeed("K11", "Hình học", DayOfWeek.FRIDAY, LocalTime.of(19, 30), "Tạ Gia Khang"),
            new AssignmentSeed("K11", "Hình học", DayOfWeek.FRIDAY, LocalTime.of(19, 30), "Nguyễn Vân Anh"),
            new AssignmentSeed("K11", "Hình học", DayOfWeek.FRIDAY, LocalTime.of(19, 30), "Võ Lê Trí Tín"),
            new AssignmentSeed("K12", "Hình học", DayOfWeek.SATURDAY, LocalTime.of(13, 0), "Nguyễn Hữu Chí"),
            new AssignmentSeed("K12", "Hình học", DayOfWeek.SATURDAY, LocalTime.of(13, 0), "Nguyễn Anh Tú"),
            new AssignmentSeed("K12", "Hình học", DayOfWeek.SATURDAY, LocalTime.of(13, 0), "Nguyễn Quỳnh Mai"),
            new AssignmentSeed("K11", "Hình học", DayOfWeek.SATURDAY, LocalTime.of(14, 30), "Nguyễn Anh Tú"),
            new AssignmentSeed("K11", "Hình học", DayOfWeek.SATURDAY, LocalTime.of(14, 30), "Nguyễn Quỳnh Mai"),
            new AssignmentSeed("K11", "Hình học", DayOfWeek.SATURDAY, LocalTime.of(14, 30), "Nguyễn Hữu Chí"),
            new AssignmentSeed("K11", "Hình học", DayOfWeek.SATURDAY, LocalTime.of(14, 30), "Nguyễn Nhật Khang"),
            new AssignmentSeed("K10", "Đại số", DayOfWeek.SUNDAY, LocalTime.of(14, 0), "Lê Trần Hoàng Ngân"),
            new AssignmentSeed("K10", "Đại số", DayOfWeek.SUNDAY, LocalTime.of(17, 30), "Nguyễn Ngọc Hữu Ân"),
            new AssignmentSeed("K10", "Đại số", DayOfWeek.SUNDAY, LocalTime.of(17, 30), "Nguyễn Phi Thường"),
            new AssignmentSeed("K10", "Hình học", DayOfWeek.SATURDAY, LocalTime.of(16, 15), "Lê Trần Hoàng Ngân"),
            new AssignmentSeed("K10", "Hình học", DayOfWeek.SATURDAY, LocalTime.of(16, 15), "Nguyễn Ngọc Hữu Ân"),
            new AssignmentSeed("K10", "Hình học", DayOfWeek.SATURDAY, LocalTime.of(16, 15), "Nguyễn Thiện Nhân"),
            new AssignmentSeed("K10", "Hình học", DayOfWeek.SATURDAY, LocalTime.of(16, 15), "Nguyễn Bảo Ân"),
            new AssignmentSeed("K10", "Hình học", DayOfWeek.SATURDAY, LocalTime.of(18, 0), "Nguyễn Ngọc Hữu Ân"),
            new AssignmentSeed("VDC", "VDC", DayOfWeek.SUNDAY, LocalTime.of(10, 30), "Tạ Gia Khang"),
            new AssignmentSeed("VDC", "VDC", DayOfWeek.SUNDAY, LocalTime.of(10, 30), "Nguyễn Bảo Ân"));

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        log.info(">>> Employee RA workbook initializer started");
        seedUsers();
        syncEmployeeRATemplates();
        log.info(">>> Employee RA workbook initializer finished");
    }

    private void seedUsers() {
        for (EmployeeSeed seed : EMPLOYEE_SEEDS) {
            if (userRepository.existsByEmail(seed.email())) {
                log.debug(">>> Skipping seeded user because email already exists: email={}", seed.email());
                continue;
            }
            Role role = roleRepository.findByName(seed.roleName());
            if (role == null) {
                throw new IdInvalidException("Role with name " + seed.roleName() + " does not exist");
            }
            userService.createUser(ReqCreateUserDTO.builder()
                    .fullName(seed.fullName())
                    .phoneNumber(seed.phoneNumber())
                    .fbLink(seed.fbLink())
                    .email(seed.email())
                    .password(seed.phoneNumber())
                    .roleId(role.getId())
                    .build());
            log.info(">>> Seeded user from workbook data: email={}, roleName={}", seed.email(), seed.roleName());
        }
    }

    private void syncEmployeeRATemplates() {
        Map<String, User> usersByFullName = userRepository.findAll().stream()
                .collect(Collectors.toMap(User::getFullName, user -> user, (first, second) -> first,
                        LinkedHashMap::new));
        Map<String, LessonType> lessonTypesByName = lessonTypeRepository.findAll().stream()
                .collect(Collectors.toMap(LessonType::getName, lessonType -> lessonType, (first, second) -> first,
                        LinkedHashMap::new));

        Map<String, List<AssignmentSeed>> assignmentsByGrade = ASSIGNMENT_SEEDS.stream()
                .collect(Collectors.groupingBy(AssignmentSeed::gradeName, LinkedHashMap::new, Collectors.toList()));

        for (Map.Entry<String, List<AssignmentSeed>> entry : assignmentsByGrade.entrySet()) {
            String gradeName = entry.getKey();
            TimetableTemplate timetableTemplate = timetableTemplateRepository
                    .findFirstByGradeNameIgnoreCaseAndActiveTrueAndApplyFromLessThanEqualOrderByApplyFromDescSchoolYearDesc(
                            gradeName, LocalDate.now())
                    .orElseThrow(() -> new IdInvalidException(
                            "Khong tim thay timetable template hien hanh cho gradeName " + gradeName));

            alignTimetableTemplateWithWorkbookData(timetableTemplate);

            List<ReqEmployeeRATemplateItemDTO> items = buildEmployeeTemplateItems(entry.getValue(), usersByFullName,
                    lessonTypesByName);
            String templateName = timetableTemplate.getName() + TEMPLATE_SUFFIX;

            EmployeeRATemplate existingTemplate = employeeRATemplateRepository
                    .findByTimetableTemplateId(timetableTemplate.getId())
                    .orElse(null);
            if (existingTemplate == null) {
                employeeRATemplateService.createEmployeeRATemplate(ReqCreateEmployeeRATemplateDTO.builder()
                        .name(templateName)
                        .timetableTemplateId(timetableTemplate.getId())
                        .items(items)
                        .build());
                log.info(">>> Seeded employee RA template from workbook data: gradeName={}, templateName={}", gradeName,
                        templateName);
            } else {
                employeeRATemplateService.updateEmployeeRATemplate(existingTemplate.getId(),
                        ReqUpdateEmployeeRATemplateDTO.builder()
                                .name(templateName)
                                .timetableTemplateId(timetableTemplate.getId())
                                .items(items)
                                .build());
                log.info(">>> Updated employee RA template from workbook data: gradeName={}, templateId={}", gradeName,
                        existingTemplate.getId());
            }
        }
    }

    private List<ReqEmployeeRATemplateItemDTO> buildEmployeeTemplateItems(List<AssignmentSeed> assignments,
            Map<String, User> usersByFullName, Map<String, LessonType> lessonTypesByName) {
        int sortOrder = 1;
        List<ReqEmployeeRATemplateItemDTO> items = new java.util.ArrayList<>();
        for (AssignmentSeed assignment : assignments) {
            User user = usersByFullName.get(assignment.employeeFullName());
            if (user == null) {
                throw new IdInvalidException("Khong tim thay user cho ten nhan su " + assignment.employeeFullName());
            }
            LessonType lessonType = lessonTypesByName.get(assignment.lessonTypeName());
            if (lessonType == null) {
                throw new IdInvalidException("Khong tim thay lesson type " + assignment.lessonTypeName());
            }

            items.add(ReqEmployeeRATemplateItemDTO.builder()
                    .lessonTypeId(lessonType.getId())
                    .userUuid(user.getId())
                    .dayOfWeek(assignment.dayOfWeek())
                    .startTime(assignment.startTime())
                    .sortOrder(sortOrder++)
                    .build());
        }
        return items;
    }

    private void alignTimetableTemplateWithWorkbookData(TimetableTemplate timetableTemplate) {
        if (!"K12".equalsIgnoreCase(timetableTemplate.getGrade().getName())) {
            return;
        }

        TimetableTemplateItem geometryThursdayAfternoon = timetableTemplate.getItems().stream()
                .filter(item -> "Hình học".equalsIgnoreCase(item.getLessonType().getName()))
                .filter(item -> item.getDayOfWeek() == DayOfWeek.THURSDAY)
                .filter(item -> item.getStartTime().equals(LocalTime.of(15, 0)))
                .findFirst()
                .orElse(null);
        boolean alreadyAligned = timetableTemplate.getItems().stream()
                .anyMatch(item -> "Hình học".equalsIgnoreCase(item.getLessonType().getName())
                        && item.getDayOfWeek() == DayOfWeek.THURSDAY
                        && item.getStartTime().equals(LocalTime.of(15, 30)));

        if (geometryThursdayAfternoon != null && !alreadyAligned) {
            geometryThursdayAfternoon.setStartTime(LocalTime.of(15, 30));
            timetableTemplateRepository.save(timetableTemplate);
            log.info(">>> Adjusted timetable slot to match workbook data: timetableTemplateId={}, lessonType=Hình học, dayOfWeek=THURSDAY, startTime=15:30",
                    timetableTemplate.getId());
        }
    }
}
