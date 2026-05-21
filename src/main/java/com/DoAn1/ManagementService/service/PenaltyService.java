package com.DoAn1.ManagementService.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreatePenaltyDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdatePenaltyDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResPenaltyDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResPenaltyTagDTO;
import com.DoAn1.ManagementService.domain.table.Lesson;
import com.DoAn1.ManagementService.domain.table.Penalty;
import com.DoAn1.ManagementService.domain.table.PenaltyTag;
import com.DoAn1.ManagementService.domain.table.User;
import com.DoAn1.ManagementService.repository.LessonRepository;
import com.DoAn1.ManagementService.repository.PenaltyRepository;
import com.DoAn1.ManagementService.repository.PenaltyTagRepository;
import com.DoAn1.ManagementService.repository.UserRepository;
import com.DoAn1.ManagementService.util.error.IdInvalidException;

@Service
public class PenaltyService {
    private static final String STUDENT_ROLE_NAME = "STUDENT";
    private static final Logger log = LoggerFactory.getLogger(PenaltyService.class);

    private final PenaltyRepository penaltyRepository;
    private final LessonRepository lessonRepository;
    private final UserRepository userRepository;
    private final PenaltyTagRepository penaltyTagRepository;

    public PenaltyService(PenaltyRepository penaltyRepository, LessonRepository lessonRepository,
            UserRepository userRepository, PenaltyTagRepository penaltyTagRepository) {
        this.penaltyRepository = penaltyRepository;
        this.lessonRepository = lessonRepository;
        this.userRepository = userRepository;
        this.penaltyTagRepository = penaltyTagRepository;
    }

    private Lesson resolveLesson(UUID lessonUuid) {
        log.debug(">>> Resolving lesson for penalty: lessonUuid={}", lessonUuid);
        return lessonRepository.findById(lessonUuid)
                .orElseThrow(() -> new IdInvalidException("Lesson with id " + lessonUuid + " does not exist"));
    }

    private User resolveUser(UUID userUuid) {
        log.debug(">>> Resolving user for penalty: userUuid={}", userUuid);
        return userRepository.findById(userUuid)
                .orElseThrow(() -> new IdInvalidException("User with user_uuid " + userUuid + " does not exist"));
    }

    private void validateNonStudentUser(User user) {
        if (user.getRole() == null) {
            log.warn(">>> Penalty validation failed because user has no role: userUuid={}", user.getId());
            throw new IllegalArgumentException("User chua co role, khong the ghi penalty");
        }
        if (STUDENT_ROLE_NAME.equalsIgnoreCase(user.getRole().getName())) {
            log.warn(">>> Penalty validation failed because user is student: userUuid={}", user.getId());
            throw new IllegalArgumentException("Penalty nay khong ap dung cho student");
        }
    }

    private Set<PenaltyTag> resolveTags(Set<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            log.debug(">>> No penalty tags provided");
            return new HashSet<>();
        }
        log.debug(">>> Resolving penalty tags: tagCount={}", tagIds.size());
        List<PenaltyTag> tags = penaltyTagRepository.findAllById(tagIds);
        if (tags.size() != tagIds.size()) {
            log.warn(">>> Penalty tag resolution failed because one or more tags do not exist: requestedTagIds={}",
                    tagIds);
            throw new IdInvalidException("Mot hoac nhieu penalty tag khong ton tai");
        }
        return new HashSet<>(tags);
    }

    private ResPenaltyDTO convertToDTO(Penalty penalty) {
        return ResPenaltyDTO.builder()
                .id(penalty.getId())
                .lesson(ResPenaltyDTO.LessonInfo.builder()
                        .lessonUuid(penalty.getLesson().getId())
                        .weekUuid(penalty.getLesson().getStudyWeek().getId())
                        .weekNumber(penalty.getLesson().getStudyWeek().getWeekNumber())
                        .schoolYear(penalty.getLesson().getStudyWeek().getSchoolYear())
                        .lessonTypeUuid(penalty.getLesson().getLessonType().getId())
                        .lessonTypeName(penalty.getLesson().getLessonType().getName())
                        .lessonDate(penalty.getLesson().getLessonDate())
                        .lessonStartTime(penalty.getLesson().getLessonStartTime())
                        .build())
                .user(ResPenaltyDTO.UserInfo.builder()
                        .userUuid(penalty.getUser().getId())
                        .fullName(penalty.getUser().getFullName())
                        .email(penalty.getUser().getEmail())
                        .roleName(penalty.getUser().getRole() == null ? null : penalty.getUser().getRole().getName())
                        .build())
                .content(penalty.getContent())
                .tags(penalty.getTags() == null ? Set.of() : penalty.getTags().stream()
                        .map(tag -> ResPenaltyTagDTO.builder()
                                .id(tag.getId())
                                .name(tag.getName())
                                .description(tag.getDescription())
                                .createdAt(tag.getCreatedAt())
                                .updatedAt(tag.getUpdatedAt())
                                .createdBy(tag.getCreatedBy())
                                .updatedBy(tag.getUpdatedBy())
                                .build())
                        .collect(Collectors.toSet()))
                .createdAt(penalty.getCreatedAt())
                .updatedAt(penalty.getUpdatedAt())
                .createdBy(penalty.getCreatedBy())
                .updatedBy(penalty.getUpdatedBy())
                .build();
    }

    @Transactional
    public ResPenaltyDTO createPenalty(ReqCreatePenaltyDTO request) {
        log.info(">>> Creating penalty: lessonUuid={}, userUuid={}", request.getLessonUuid(), request.getUserUuid());
        Lesson lesson = resolveLesson(request.getLessonUuid());
        User user = resolveUser(request.getUserUuid());
        validateNonStudentUser(user);

        Penalty penalty = Penalty.builder()
                .lesson(lesson)
                .user(user)
                .content(request.getContent())
                .tags(resolveTags(request.getTagIds()))
                .build();
        Penalty savedPenalty = penaltyRepository.save(penalty);
        log.info(">>> Penalty created successfully: id={}, userUuid={}, lessonUuid={}", savedPenalty.getId(),
                savedPenalty.getUser().getId(), savedPenalty.getLesson().getId());
        return convertToDTO(savedPenalty);
    }

    @Transactional(readOnly = true)
    public List<ResPenaltyDTO> fetchAllPenalties() {
        log.debug(">>> Fetching all penalties");
        return penaltyRepository.findAll().stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResPenaltyDTO fetchPenaltyById(UUID id) {
        log.debug(">>> Fetching penalty by id: id={}", id);
        Penalty penalty = penaltyRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Penalty with id " + id + " does not exist"));
        return convertToDTO(penalty);
    }

    @Transactional
    public ResPenaltyDTO updatePenalty(UUID id, ReqUpdatePenaltyDTO request) {
        log.info(">>> Updating penalty: id={}", id);
        Penalty penalty = penaltyRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Penalty with id " + id + " does not exist"));

        if (request.getLessonUuid() != null) {
            penalty.setLesson(resolveLesson(request.getLessonUuid()));
        }
        if (request.getUserUuid() != null) {
            User user = resolveUser(request.getUserUuid());
            validateNonStudentUser(user);
            penalty.setUser(user);
        }
        if (request.getContent() != null) {
            penalty.setContent(request.getContent());
        }
        if (request.getTagIds() != null) {
            penalty.setTags(resolveTags(request.getTagIds()));
        }

        Penalty savedPenalty = penaltyRepository.save(penalty);
        log.info(">>> Penalty updated successfully: id={}, userUuid={}, lessonUuid={}", savedPenalty.getId(),
                savedPenalty.getUser().getId(), savedPenalty.getLesson().getId());
        return convertToDTO(savedPenalty);
    }

    @Transactional
    public void deletePenalty(UUID id) {
        log.info(">>> Deleting penalty: id={}", id);
        Penalty penalty = penaltyRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Penalty with id " + id + " does not exist"));
        penaltyRepository.delete(penalty);
        log.info(">>> Penalty deleted successfully: id={}", id);
    }
}
