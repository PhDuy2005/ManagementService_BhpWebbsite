package com.DoAn1.ManagementService.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreatePeriodSettingDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqPeriodSettingLessonTypeItemDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdatePeriodSettingDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResGradeDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResPeriodSettingDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResPeriodSettingLessonTypeDTO;
import com.DoAn1.ManagementService.domain.table.Grade;
import com.DoAn1.ManagementService.domain.table.LessonType;
import com.DoAn1.ManagementService.domain.table.PeriodSetting;
import com.DoAn1.ManagementService.domain.table.PeriodSettingLessonType;
import com.DoAn1.ManagementService.repository.GradeRepository;
import com.DoAn1.ManagementService.repository.LessonTypeRepository;
import com.DoAn1.ManagementService.repository.PeriodRepository;
import com.DoAn1.ManagementService.repository.PeriodSettingRepository;
import com.DoAn1.ManagementService.util.error.IdInvalidException;

@Service
public class PeriodSettingService {
    private static final Logger log = LoggerFactory.getLogger(PeriodSettingService.class);
    private final PeriodSettingRepository periodSettingRepository;
    private final GradeRepository gradeRepository;
    private final LessonTypeRepository lessonTypeRepository;
    private final PeriodRepository periodRepository;

    public PeriodSettingService(PeriodSettingRepository periodSettingRepository, GradeRepository gradeRepository,
            LessonTypeRepository lessonTypeRepository, PeriodRepository periodRepository) {
        this.periodSettingRepository = periodSettingRepository;
        this.gradeRepository = gradeRepository;
        this.lessonTypeRepository = lessonTypeRepository;
        this.periodRepository = periodRepository;
    }

    private ResPeriodSettingLessonTypeDTO convertLessonTypeConfigToDTO(PeriodSettingLessonType config) {
        return ResPeriodSettingLessonTypeDTO.builder()
                .id(config.getId())
                .lessonTypeId(config.getLessonType().getId())
                .lessonTypeName(config.getLessonType().getName())
                .lessonTime(config.getLessonType().getLessonTime())
                .lessonsPerWeek(config.getLessonsPerWeek())
                .sortOrder(config.getSortOrder())
                .build();
    }

    private ResPeriodSettingDTO convertToDTO(PeriodSetting periodSetting) {
        List<ResPeriodSettingLessonTypeDTO> lessonTypeConfigs = new ArrayList<>();
        if (periodSetting.getLessonTypeConfigs() != null) {
            lessonTypeConfigs = periodSetting.getLessonTypeConfigs().stream()
                    .sorted(Comparator.comparing(PeriodSettingLessonType::getSortOrder))
                    .map(this::convertLessonTypeConfigToDTO)
                    .toList();
        }

        return ResPeriodSettingDTO.builder()
                .id(periodSetting.getId())
                .name(periodSetting.getName())
                .numberOfWeek(periodSetting.getNumberOfWeek())
                .grade(ResGradeDTO.builder()
                        .id(periodSetting.getGrade().getId())
                        .name(periodSetting.getGrade().getName())
                        .build())
                .applyFrom(periodSetting.getApplyFrom())
                .schoolYear(periodSetting.getSchoolYear())
                .tuition(periodSetting.getTuition())
                .lessonTypeConfigs(lessonTypeConfigs)
                .createdAt(periodSetting.getCreatedAt())
                .updatedAt(periodSetting.getUpdatedAt())
                .createdBy(periodSetting.getCreatedBy())
                .updatedBy(periodSetting.getUpdatedBy())
                .build();
    }

    private Grade resolveGrade(Long gradeId) {
        log.debug(">>> Resolving grade for period setting: gradeId={}", gradeId);
        return gradeRepository.findById(gradeId)
                .orElseThrow(() -> new IdInvalidException("Grade with id " + gradeId + " does not exist"));
    }

    private List<PeriodSettingLessonType> buildLessonTypeConfigs(PeriodSetting periodSetting,
            List<ReqPeriodSettingLessonTypeItemDTO> items) {
        if (items == null || items.isEmpty()) {
            log.debug(">>> No period setting lesson type configs provided for periodSettingId={}", periodSetting.getId());
            return new ArrayList<>();
        }

        log.debug(">>> Building period setting lesson type configs: periodSettingId={}, itemCount={}",
                periodSetting.getId(), items.size());
        List<PeriodSettingLessonType> configs = new ArrayList<>();
        for (ReqPeriodSettingLessonTypeItemDTO item : items) {
            LessonType lessonType = lessonTypeRepository.findById(item.getLessonTypeId())
                    .orElseThrow(() -> new IdInvalidException(
                            "Lesson type with id " + item.getLessonTypeId() + " does not exist"));
            configs.add(PeriodSettingLessonType.builder()
                    .periodSetting(periodSetting)
                    .lessonType(lessonType)
                    .lessonsPerWeek(item.getLessonsPerWeek())
                    .sortOrder(item.getSortOrder())
                    .build());
        }
        return configs;
    }

    @Transactional
    public ResPeriodSettingDTO createPeriodSetting(ReqCreatePeriodSettingDTO request) {
        log.info(">>> Creating period setting: name={}, gradeId={}, schoolYear={}, numberOfWeek={}",
                request.getName(), request.getGradeId(), request.getSchoolYear(), request.getNumberOfWeek());
        PeriodSetting periodSetting = PeriodSetting.builder()
                .name(request.getName())
                .numberOfWeek(request.getNumberOfWeek())
                .grade(resolveGrade(request.getGradeId()))
                .applyFrom(request.getApplyFrom())
                .schoolYear(request.getSchoolYear())
                .tuition(request.getTuition())
                .build();
        periodSetting.setLessonTypeConfigs(buildLessonTypeConfigs(periodSetting, request.getLessonTypeConfigs()));

        PeriodSetting savedPeriodSetting = periodSettingRepository.save(periodSetting);
        log.info(">>> Period setting created successfully: id={}, name={}", savedPeriodSetting.getId(),
                savedPeriodSetting.getName());
        return convertToDTO(savedPeriodSetting);
    }

    @Transactional(readOnly = true)
    public List<ResPeriodSettingDTO> fetchAllPeriodSettings() {
        log.debug(">>> Fetching all period settings");
        return periodSettingRepository.findAll().stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResPeriodSettingDTO fetchPeriodSettingById(UUID id) {
        log.debug(">>> Fetching period setting by id: id={}", id);
        PeriodSetting periodSetting = periodSettingRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Period setting with id " + id + " does not exist"));
        return convertToDTO(periodSetting);
    }

    public PeriodSetting getPeriodSettingEntity(UUID id) {
        log.debug(">>> Fetching period setting entity by id: id={}", id);
        return periodSettingRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Period setting with id " + id + " does not exist"));
    }

    @Transactional
    public ResPeriodSettingDTO updatePeriodSetting(UUID id, ReqUpdatePeriodSettingDTO request) {
        log.info(">>> Updating period setting: id={}", id);
        PeriodSetting periodSetting = periodSettingRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Period setting with id " + id + " does not exist"));

        if (request.getName() != null) {
            periodSetting.setName(request.getName());
        }
        if (request.getNumberOfWeek() != null) {
            periodSetting.setNumberOfWeek(request.getNumberOfWeek());
        }
        if (request.getGradeId() != null) {
            periodSetting.setGrade(resolveGrade(request.getGradeId()));
        }
        if (request.getApplyFrom() != null) {
            periodSetting.setApplyFrom(request.getApplyFrom());
        }
        if (request.getSchoolYear() != null) {
            periodSetting.setSchoolYear(request.getSchoolYear());
        }
        if (request.getTuition() != null) {
            periodSetting.setTuition(request.getTuition());
        }
        if (request.getLessonTypeConfigs() != null) {
            log.debug(">>> Replacing period setting lesson type configs: id={}, itemCount={}", id,
                    request.getLessonTypeConfigs().size());
            periodSetting.getLessonTypeConfigs().clear();
            periodSetting.getLessonTypeConfigs()
                    .addAll(buildLessonTypeConfigs(periodSetting, request.getLessonTypeConfigs()));
        }

        PeriodSetting savedPeriodSetting = periodSettingRepository.save(periodSetting);
        log.info(">>> Period setting updated successfully: id={}, name={}", savedPeriodSetting.getId(),
                savedPeriodSetting.getName());
        return convertToDTO(savedPeriodSetting);
    }

    @Transactional
    public void deletePeriodSetting(UUID id) {
        log.info(">>> Deleting period setting: id={}", id);
        PeriodSetting periodSetting = periodSettingRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Period setting with id " + id + " does not exist"));
        if (periodRepository.countByPeriodSettingId(id) > 0) {
            log.warn(">>> Delete period setting rejected because it is already used by period: id={}", id);
            throw new IllegalArgumentException("Khong the xoa period setting da duoc su dung boi period");
        }
        periodSettingRepository.delete(periodSetting);
        log.info(">>> Period setting deleted successfully: id={}", id);
    }
}
