package com.DoAn1.ManagementService.service;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateEmployeeRATemplateDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqEmployeeRATemplateItemDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateEmployeeRATemplateDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResEmployeeRATemplateDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResEmployeeRATemplateItemDTO;
import com.DoAn1.ManagementService.domain.table.EmployeeRATemplate;
import com.DoAn1.ManagementService.domain.table.EmployeeRATemplateItem;
import com.DoAn1.ManagementService.domain.table.LessonType;
import com.DoAn1.ManagementService.domain.table.TimetableTemplate;
import com.DoAn1.ManagementService.domain.table.TimetableTemplateItem;
import com.DoAn1.ManagementService.domain.table.User;
import com.DoAn1.ManagementService.repository.EmployeeRATemplateItemRepository;
import com.DoAn1.ManagementService.repository.EmployeeRATemplateRepository;
import com.DoAn1.ManagementService.repository.LessonTypeRepository;
import com.DoAn1.ManagementService.repository.UserRepository;
import com.DoAn1.ManagementService.util.error.IdInvalidException;

@Service
public class EmployeeRATemplateService {
    private static final Logger log = LoggerFactory.getLogger(EmployeeRATemplateService.class);
    private static final String STUDENT_ROLE_NAME = "STUDENT";

    private final EmployeeRATemplateRepository employeeRATemplateRepository;
    private final EmployeeRATemplateItemRepository employeeRATemplateItemRepository;
    private final TimetableTemplateService timetableTemplateService;
    private final LessonTypeRepository lessonTypeRepository;
    private final UserRepository userRepository;

    public EmployeeRATemplateService(EmployeeRATemplateRepository employeeRATemplateRepository,
            EmployeeRATemplateItemRepository employeeRATemplateItemRepository,
            TimetableTemplateService timetableTemplateService, LessonTypeRepository lessonTypeRepository,
            UserRepository userRepository) {
        this.employeeRATemplateRepository = employeeRATemplateRepository;
        this.employeeRATemplateItemRepository = employeeRATemplateItemRepository;
        this.timetableTemplateService = timetableTemplateService;
        this.lessonTypeRepository = lessonTypeRepository;
        this.userRepository = userRepository;
    }

    private record TemplateSlot(UUID lessonTypeId, UUID userUuid, DayOfWeek dayOfWeek, LocalTime startTime) {
    }

    private LessonType resolveLessonType(UUID lessonTypeId) {
        return lessonTypeRepository.findById(lessonTypeId)
                .orElseThrow(() -> new IdInvalidException("Lesson type with id " + lessonTypeId + " does not exist"));
    }

    private User resolveNonStudentUser(UUID userUuid) {
        User user = userRepository.findById(userUuid)
                .orElseThrow(() -> new IdInvalidException("User with user_uuid " + userUuid + " does not exist"));
        if (user.getRole() == null) {
            throw new IllegalArgumentException("User chua co role, khong the dua vao employee RA template");
        }
        if (STUDENT_ROLE_NAME.equalsIgnoreCase(user.getRole().getName())) {
            throw new IllegalArgumentException("Employee RA template khong ap dung cho student");
        }
        return user;
    }

    private void validateItemMatchesTimetableTemplate(TimetableTemplate timetableTemplate,
            ReqEmployeeRATemplateItemDTO item) {
        boolean matched = timetableTemplate.getItems() != null && timetableTemplate.getItems().stream()
                .anyMatch(templateItem -> templateItem.getLessonType().getId().equals(item.getLessonTypeId())
                        && templateItem.getDayOfWeek().equals(item.getDayOfWeek())
                        && templateItem.getStartTime().equals(item.getStartTime()));
        if (!matched) {
            throw new IllegalArgumentException(
                    "Employee RA template item phai khop voi mot slot da ton tai trong timetable template");
        }
    }

    private List<EmployeeRATemplateItem> buildItems(EmployeeRATemplate employeeRATemplate, TimetableTemplate timetableTemplate,
            List<ReqEmployeeRATemplateItemDTO> items) {
        if (items == null || items.isEmpty()) {
            return new ArrayList<>();
        }

        List<EmployeeRATemplateItem> results = new ArrayList<>();
        Set<TemplateSlot> seenSlots = new HashSet<>();
        for (ReqEmployeeRATemplateItemDTO item : items) {
            validateItemMatchesTimetableTemplate(timetableTemplate, item);
            TemplateSlot slot = new TemplateSlot(item.getLessonTypeId(), item.getUserUuid(), item.getDayOfWeek(),
                    item.getStartTime());
            if (!seenSlots.add(slot)) {
                throw new IllegalArgumentException(
                        "Item bi trung trong cung payload (lessonType + user + dayOfWeek + startTime): lessonTypeId="
                                + item.getLessonTypeId() + ", userUuid=" + item.getUserUuid() + ", dayOfWeek="
                                + item.getDayOfWeek() + ", startTime=" + item.getStartTime());
            }
            results.add(EmployeeRATemplateItem.builder()
                    .employeeRATemplate(employeeRATemplate)
                    .lessonType(resolveLessonType(item.getLessonTypeId()))
                    .user(resolveNonStudentUser(item.getUserUuid()))
                    .dayOfWeek(item.getDayOfWeek())
                    .startTime(item.getStartTime())
                    .sortOrder(item.getSortOrder())
                    .build());
        }
        return results;
    }

    private ResEmployeeRATemplateItemDTO convertItemToDTO(EmployeeRATemplateItem item) {
        return ResEmployeeRATemplateItemDTO.builder()
                .id(item.getId())
                .lessonTypeId(item.getLessonType().getId())
                .lessonTypeName(item.getLessonType().getName())
                .userUuid(item.getUser().getId())
                .fullName(item.getUser().getFullName())
                .email(item.getUser().getEmail())
                .roleName(item.getUser().getRole() == null ? null : item.getUser().getRole().getName())
                .dayOfWeek(item.getDayOfWeek())
                .startTime(item.getStartTime())
                .sortOrder(item.getSortOrder())
                .build();
    }

    private ResEmployeeRATemplateDTO convertToDTO(EmployeeRATemplate employeeRATemplate) {
        return ResEmployeeRATemplateDTO.builder()
                .id(employeeRATemplate.getId())
                .name(employeeRATemplate.getName())
                .timetableTemplateId(employeeRATemplate.getTimetableTemplate().getId())
                .timetableTemplateName(employeeRATemplate.getTimetableTemplate().getName())
                .items(employeeRATemplate.getItems() == null ? List.of() : employeeRATemplate.getItems().stream()
                        .sorted(Comparator.comparing(EmployeeRATemplateItem::getSortOrder)
                                .thenComparing(EmployeeRATemplateItem::getDayOfWeek)
                                .thenComparing(EmployeeRATemplateItem::getStartTime))
                        .map(this::convertItemToDTO)
                        .toList())
                .createdAt(employeeRATemplate.getCreatedAt())
                .updatedAt(employeeRATemplate.getUpdatedAt())
                .createdBy(employeeRATemplate.getCreatedBy())
                .updatedBy(employeeRATemplate.getUpdatedBy())
                .build();
    }

    @Transactional
    public ResEmployeeRATemplateDTO createEmployeeRATemplate(ReqCreateEmployeeRATemplateDTO request) {
        log.info(">>> Creating employee RA template: name={}, timetableTemplateId={}", request.getName(),
                request.getTimetableTemplateId());
        if (employeeRATemplateRepository.existsByTimetableTemplateId(request.getTimetableTemplateId())) {
            throw new IllegalArgumentException("Timetable template nay da co employee RA template");
        }

        TimetableTemplate timetableTemplate = timetableTemplateService.getTimetableTemplateEntity(request.getTimetableTemplateId());
        EmployeeRATemplate employeeRATemplate = EmployeeRATemplate.builder()
                .name(request.getName())
                .timetableTemplate(timetableTemplate)
                .build();
        employeeRATemplate.setItems(buildItems(employeeRATemplate, timetableTemplate, request.getItems()));

        EmployeeRATemplate savedTemplate = employeeRATemplateRepository.save(employeeRATemplate);
        log.info(">>> Employee RA template created successfully: id={}", savedTemplate.getId());
        return convertToDTO(savedTemplate);
    }

    @Transactional(readOnly = true)
    public List<ResEmployeeRATemplateDTO> fetchAllEmployeeRATemplates() {
        log.debug(">>> Fetching all employee RA templates");
        return employeeRATemplateRepository.findAll().stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResEmployeeRATemplateDTO fetchEmployeeRATemplateById(UUID id) {
        log.debug(">>> Fetching employee RA template by id: id={}", id);
        return convertToDTO(getEmployeeRATemplateEntity(id));
    }

    @Transactional(readOnly = true)
    public ResEmployeeRATemplateDTO fetchEmployeeRATemplateByTimetableTemplateId(UUID timetableTemplateId) {
        log.debug(">>> Fetching employee RA template by timetableTemplateId: timetableTemplateId={}", timetableTemplateId);
        EmployeeRATemplate employeeRATemplate = employeeRATemplateRepository.findByTimetableTemplateId(timetableTemplateId)
                .orElseThrow(() -> new IdInvalidException(
                        "Employee RA template with timetableTemplateId " + timetableTemplateId + " does not exist"));
        return convertToDTO(employeeRATemplate);
    }

    public EmployeeRATemplate getEmployeeRATemplateEntity(UUID id) {
        return employeeRATemplateRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Employee RA template with id " + id + " does not exist"));
    }

    public java.util.Optional<EmployeeRATemplate> findByTimetableTemplateId(UUID timetableTemplateId) {
        return employeeRATemplateRepository.findByTimetableTemplateId(timetableTemplateId);
    }

    @Transactional
    public ResEmployeeRATemplateDTO updateEmployeeRATemplate(UUID id, ReqUpdateEmployeeRATemplateDTO request) {
        log.info(">>> Updating employee RA template: id={}", id);
        EmployeeRATemplate employeeRATemplate = getEmployeeRATemplateEntity(id);

        TimetableTemplate nextTimetableTemplate = request.getTimetableTemplateId() != null
                ? timetableTemplateService.getTimetableTemplateEntity(request.getTimetableTemplateId())
                : employeeRATemplate.getTimetableTemplate();

        if (request.getTimetableTemplateId() != null
                && !request.getTimetableTemplateId().equals(employeeRATemplate.getTimetableTemplate().getId())
                && employeeRATemplateRepository.existsByTimetableTemplateId(request.getTimetableTemplateId())) {
            throw new IllegalArgumentException("Timetable template nay da co employee RA template");
        }

        if (request.getName() != null) {
            employeeRATemplate.setName(request.getName());
        }
        if (request.getTimetableTemplateId() != null) {
            employeeRATemplate.setTimetableTemplate(nextTimetableTemplate);
        }
        if (request.getItems() != null) {
            // Xay dung va validate item moi truoc (dedupe + khop timetable template),
            // de neu payload loi thi khong xoa nham item cu.
            List<EmployeeRATemplateItem> newItems = buildItems(employeeRATemplate, nextTimetableTemplate,
                    request.getItems());
            // Xoa item cu bang orphanRemoval (khong dung query SQL): clear() danh dau item
            // cu de xoa, flush() ep Hibernate chay DELETE NGAY, truoc khi insert item moi
            // -> tranh dung unique constraint (UK72k471cj5uqt9kf2gs0xcgty1).
            employeeRATemplate.getItems().clear();
            employeeRATemplateItemRepository.flush();
            employeeRATemplate.getItems().addAll(newItems);
        }

        EmployeeRATemplate savedTemplate = employeeRATemplateRepository.save(employeeRATemplate);
        log.info(">>> Employee RA template updated successfully: id={}", savedTemplate.getId());
        return convertToDTO(savedTemplate);
    }

    @Transactional
    public void deleteEmployeeRATemplate(UUID id) {
        log.info(">>> Deleting employee RA template: id={}", id);
        EmployeeRATemplate employeeRATemplate = getEmployeeRATemplateEntity(id);
        employeeRATemplateRepository.delete(employeeRATemplate);
        log.info(">>> Employee RA template deleted successfully: id={}", id);
    }

    public List<EmployeeRATemplateItem> findItemsForTimetableSlot(UUID timetableTemplateId, UUID lessonTypeId,
            DayOfWeek dayOfWeek, LocalTime startTime) {
        return findByTimetableTemplateId(timetableTemplateId)
                .map(EmployeeRATemplate::getItems)
                .orElse(List.of()).stream()
                .filter(item -> item.getLessonType().getId().equals(lessonTypeId))
                .filter(item -> item.getDayOfWeek().equals(dayOfWeek))
                .filter(item -> item.getStartTime().equals(startTime))
                .sorted(Comparator.comparing(EmployeeRATemplateItem::getSortOrder))
                .toList();
    }

    public boolean timetableTemplateHasMatchedSlot(TimetableTemplate timetableTemplate, UUID lessonTypeId, DayOfWeek dayOfWeek,
            LocalTime startTime) {
        return timetableTemplate.getItems() != null && timetableTemplate.getItems().stream()
                .map(TimetableTemplateItem::getLessonType)
                .map(LessonType::getId)
                .anyMatch(lessonTypeId::equals)
                && timetableTemplate.getItems().stream()
                        .anyMatch(item -> item.getLessonType().getId().equals(lessonTypeId)
                                && item.getDayOfWeek().equals(dayOfWeek)
                                && item.getStartTime().equals(startTime));
    }
}
