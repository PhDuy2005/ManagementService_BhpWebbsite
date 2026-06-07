package com.DoAn1.ManagementService.service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreatePeriodDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdatePeriodDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResGradeDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResPeriodDTO;
import com.DoAn1.ManagementService.domain.table.Grade;
import com.DoAn1.ManagementService.domain.table.Period;
import com.DoAn1.ManagementService.domain.table.PeriodSetting;
import com.DoAn1.ManagementService.domain.table.Student;
import com.DoAn1.ManagementService.domain.table.StudyWeek;
import com.DoAn1.ManagementService.domain.table.TimetableTemplate;
import com.DoAn1.ManagementService.domain.table.enums.TuitionStatus;
import com.DoAn1.ManagementService.repository.GradeRepository;
import com.DoAn1.ManagementService.repository.LessonRepository;
import com.DoAn1.ManagementService.repository.PeriodRepository;
import com.DoAn1.ManagementService.repository.StudentRepository;
import com.DoAn1.ManagementService.repository.StudyWeekRepository;
import com.DoAn1.ManagementService.util.error.IdInvalidException;

@Service
public class PeriodService {
    private static final Logger log = LoggerFactory.getLogger(PeriodService.class);
    private final PeriodRepository periodRepository;
    private final StudentRepository studentRepository;
    private final GradeRepository gradeRepository;
    private final StudyWeekRepository studyWeekRepository;
    private final LessonRepository lessonRepository;
    private final PeriodSettingService periodSettingService;
    private final TimetableTemplateService timetableTemplateService;
    private final StudentService studentService;

    public PeriodService(PeriodRepository periodRepository, StudentRepository studentRepository,
            GradeRepository gradeRepository, StudyWeekRepository studyWeekRepository,
            LessonRepository lessonRepository, PeriodSettingService periodSettingService,
            TimetableTemplateService timetableTemplateService, StudentService studentService) {
        this.periodRepository = periodRepository;
        this.studentRepository = studentRepository;
        this.gradeRepository = gradeRepository;
        this.studyWeekRepository = studyWeekRepository;
        this.lessonRepository = lessonRepository;
        this.periodSettingService = periodSettingService;
        this.timetableTemplateService = timetableTemplateService;
        this.studentService = studentService;
    }

    private record ResolvedPeriodValues(Student student, PeriodSetting periodSetting, Grade grade, Integer numberOfWeek,
            Integer weekLeft, Integer schoolYear, BigDecimal tuition, TuitionStatus tuitionStatus, LocalDate enrollDate,
            LocalDate estimateExpireDate, BigDecimal debt, String note, Integer periodStartWeek,
            TimetableTemplate timetableTemplate,
            Boolean isEdittedFromSetting, Boolean useStudyWeekStartDate) {
    }

    private ResPeriodDTO convertToDTO(Period period) {
        return ResPeriodDTO.builder()
                .id(period.getId())
                .userUuid(period.getStudent().getId())
                .studentId(period.getStudent().getStudentId())
                .weekLeft(period.getWeekLeft())
                .numberOfWeek(period.getNumberOfWeek())
                .grade(ResGradeDTO.builder()
                        .id(period.getGrade().getId())
                        .name(period.getGrade().getName())
                        .build())
                .schoolYear(period.getSchoolYear())
                .tuition(period.getTuition())
                .tuitionStatus(period.getTuitionStatus())
                .enrollDate(period.getEnrollDate())
                .estimateExpireDate(period.getEstimateExpireDate())
                .debt(period.getDebt())
                .note(period.getNote())
                .periodStartWeek(period.getPeriodStartWeek())
                .periodSetting(period.getPeriodSetting() == null ? null : periodSettingService.fetchPeriodSettingById(period.getPeriodSetting().getId()))
                .timetableTemplate(period.getTimetableTemplate() == null ? null
                        : timetableTemplateService.fetchTimetableTemplateById(period.getTimetableTemplate().getId()))
                .isEdittedFromSetting(period.getIsEdittedFromSetting())
                .useStudyWeekStartDate(period.getUseStudyWeekStartDate())
                .createdAt(period.getCreatedAt())
                .updatedAt(period.getUpdatedAt())
                .createdBy(period.getCreatedBy())
                .updatedBy(period.getUpdatedBy())
                .build();
    }

    private Student resolveStudent(UUID userUuid) {
        log.debug(">>> Resolving student for period: userUuid={}", userUuid);
        return studentRepository.findById(userUuid)
                .orElseThrow(() -> new IdInvalidException("Student with user_uuid " + userUuid + " does not exist"));
    }

    private Grade resolveGrade(Long gradeId) {
        log.debug(">>> Resolving grade for period: gradeId={}", gradeId);
        return gradeRepository.findById(gradeId)
                .orElseThrow(() -> new IdInvalidException("Grade with id " + gradeId + " does not exist"));
    }

    private LocalDate resolveEffectiveStartDate(LocalDate enrollDate, Boolean useStudyWeekStartDate) {
        if (Boolean.TRUE.equals(useStudyWeekStartDate)) {
            return enrollDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        }
        return enrollDate;
    }

    private LocalDate calculateEstimateExpireDate(LocalDate enrollDate, Integer numberOfWeek, Boolean useStudyWeekStartDate) {
        LocalDate effectiveStartDate = resolveEffectiveStartDate(enrollDate, useStudyWeekStartDate);
        LocalDate estimateExpireDate = effectiveStartDate.plusWeeks(numberOfWeek).minusDays(1);
        log.debug(">>> Calculated estimate expire date: enrollDate={}, effectiveStartDate={}, numberOfWeek={}, useStudyWeekStartDate={}, estimateExpireDate={}",
                enrollDate, effectiveStartDate, numberOfWeek, useStudyWeekStartDate, estimateExpireDate);
        return estimateExpireDate;
    }

    private Integer resolvePeriodStartWeek(Integer requestedPeriodStartWeek, Integer schoolYear, LocalDate enrollDate,
            Boolean useStudyWeekStartDate) {
        if (requestedPeriodStartWeek != null) {
            log.debug(">>> Using requested period start week: requestedPeriodStartWeek={}", requestedPeriodStartWeek);
            return requestedPeriodStartWeek;
        }

        LocalDate effectiveStartDate = resolveEffectiveStartDate(enrollDate, useStudyWeekStartDate);
        StudyWeek studyWeek = studyWeekRepository
                .findAll().stream()
                .filter(item -> item.getSchoolYear().equals(schoolYear)
                        && !effectiveStartDate.isBefore(item.getStartDate())
                        && !effectiveStartDate.isAfter(item.getEndDate()))
                .findFirst()
                .orElseThrow(() -> new IdInvalidException(
                        "Khong tim thay study week phu hop voi enrollDate " + effectiveStartDate));
        log.debug(">>> Resolved period start week from study week: schoolYear={}, effectiveStartDate={}, weekNumber={}",
                schoolYear, effectiveStartDate, studyWeek.getWeekNumber());
        return studyWeek.getWeekNumber();
    }

    private BigDecimal resolveDebt(BigDecimal requestDebt, BigDecimal tuition, TuitionStatus tuitionStatus) {
        if (requestDebt != null) {
            return requestDebt;
        }
        return switch (tuitionStatus) {
            case PAID -> BigDecimal.ZERO;
            case UNPAID -> tuition;
            case PARTIAL -> tuition;
        };
    }

    private boolean hasTemplateOverride(PeriodSetting periodSetting, Grade grade, Integer numberOfWeek, Integer schoolYear,
            BigDecimal tuition) {
        if (periodSetting == null) {
            log.debug(">>> Period has no period setting, treated as edited from setting");
            return true;
        }
        boolean hasOverride = !periodSetting.getGrade().getId().equals(grade.getId())
                || !periodSetting.getNumberOfWeek().equals(numberOfWeek)
                || !periodSetting.getSchoolYear().equals(schoolYear)
                || periodSetting.getTuition().compareTo(tuition) != 0;
        log.debug(">>> Evaluated template override: periodSettingId={}, gradeId={}, numberOfWeek={}, schoolYear={}, tuition={}, hasOverride={}",
                periodSetting.getId(), grade.getId(), numberOfWeek, schoolYear, tuition, hasOverride);
        return hasOverride;
    }

    private void refreshStudentDebt(UUID studentId) {
        BigDecimal totalDebt = periodRepository.sumDebtByStudentId(studentId);
        log.debug(">>> Refreshing student debt from periods: studentId={}, totalDebt={}", studentId, totalDebt);
        studentService.updateStudentDebt(studentId, totalDebt);
    }

    private ResolvedPeriodValues resolveCreateValues(ReqCreatePeriodDTO request) {
        log.debug(">>> Resolving create period values: userUuid={}, periodSettingId={}, gradeId={}, schoolYear={}",
                request.getUserUuid(), request.getPeriodSettingId(), request.getGradeId(), request.getSchoolYear());
        Student student = resolveStudent(request.getUserUuid());
        PeriodSetting periodSetting = request.getPeriodSettingId() == null ? null
                : periodSettingService.getPeriodSettingEntity(request.getPeriodSettingId());

        Grade grade = request.getGradeId() != null ? resolveGrade(request.getGradeId())
                : periodSetting != null ? periodSetting.getGrade() : null;
        if (grade == null) {
            throw new IllegalArgumentException("gradeId khong duoc de trong khi khong su dung period setting");
        }

        Integer numberOfWeek = request.getNumberOfWeek() != null ? request.getNumberOfWeek()
                : periodSetting != null ? periodSetting.getNumberOfWeek() : null;
        if (numberOfWeek == null) {
            throw new IllegalArgumentException("numberOfWeek khong duoc de trong khi khong su dung period setting");
        }

        Integer schoolYear = request.getSchoolYear() != null ? request.getSchoolYear()
                : periodSetting != null ? periodSetting.getSchoolYear() : null;
        if (schoolYear == null) {
            throw new IllegalArgumentException("schoolYear khong duoc de trong khi khong su dung period setting");
        }

        BigDecimal tuition = request.getTuition() != null ? request.getTuition()
                : periodSetting != null ? periodSetting.getTuition() : null;
        if (tuition == null) {
            throw new IllegalArgumentException("tuition khong duoc de trong khi khong su dung period setting");
        }
        TimetableTemplate timetableTemplate = request.getTimetableTemplateId() == null ? null
                : timetableTemplateService.getTimetableTemplateEntity(request.getTimetableTemplateId());

        Boolean useStudyWeekStartDate = request.getUseStudyWeekStartDate() == null ? Boolean.TRUE
                : request.getUseStudyWeekStartDate();
        LocalDate estimateExpireDate = calculateEstimateExpireDate(request.getEnrollDate(), numberOfWeek,
                useStudyWeekStartDate);
        Integer periodStartWeek = resolvePeriodStartWeek(request.getPeriodStartWeek(), schoolYear, request.getEnrollDate(),
                useStudyWeekStartDate);
        Integer weekLeft = request.getWeekLeft() != null ? request.getWeekLeft() : numberOfWeek;
        BigDecimal debt = resolveDebt(request.getDebt(), tuition, request.getTuitionStatus());
        Boolean isEdittedFromSetting = hasTemplateOverride(periodSetting, grade, numberOfWeek, schoolYear, tuition);

        return new ResolvedPeriodValues(student, periodSetting, grade, numberOfWeek, weekLeft, schoolYear, tuition,
                request.getTuitionStatus(), request.getEnrollDate(), estimateExpireDate, debt, request.getNote(),
                periodStartWeek, timetableTemplate, isEdittedFromSetting, useStudyWeekStartDate);
    }

    private ResolvedPeriodValues resolveUpdateValues(Period period, ReqUpdatePeriodDTO request) {
        log.debug(">>> Resolving update period values: periodId={}", period.getId());
        PeriodSetting periodSetting = request.getPeriodSettingId() != null
                ? periodSettingService.getPeriodSettingEntity(request.getPeriodSettingId())
                : period.getPeriodSetting();
        TimetableTemplate timetableTemplate = request.getTimetableTemplateId() != null
                ? timetableTemplateService.getTimetableTemplateEntity(request.getTimetableTemplateId())
                : period.getTimetableTemplate();

        Grade grade = request.getGradeId() != null ? resolveGrade(request.getGradeId())
                : periodSetting != null ? periodSetting.getGrade() : period.getGrade();
        Integer numberOfWeek = request.getNumberOfWeek() != null ? request.getNumberOfWeek()
                : periodSetting != null && request.getPeriodSettingId() != null ? periodSetting.getNumberOfWeek()
                        : period.getNumberOfWeek();
        Integer schoolYear = request.getSchoolYear() != null ? request.getSchoolYear()
                : periodSetting != null && request.getPeriodSettingId() != null ? periodSetting.getSchoolYear()
                        : period.getSchoolYear();
        BigDecimal tuition = request.getTuition() != null ? request.getTuition()
                : periodSetting != null && request.getPeriodSettingId() != null ? periodSetting.getTuition()
                        : period.getTuition();
        TuitionStatus tuitionStatus = request.getTuitionStatus() != null ? request.getTuitionStatus()
                : period.getTuitionStatus();
        LocalDate enrollDate = request.getEnrollDate() != null ? request.getEnrollDate() : period.getEnrollDate();
        Boolean useStudyWeekStartDate = request.getUseStudyWeekStartDate() != null ? request.getUseStudyWeekStartDate()
                : period.getUseStudyWeekStartDate();
        LocalDate estimateExpireDate = calculateEstimateExpireDate(enrollDate, numberOfWeek, useStudyWeekStartDate);
        Integer periodStartWeek = resolvePeriodStartWeek(request.getPeriodStartWeek(), schoolYear, enrollDate,
                useStudyWeekStartDate);
        Integer weekLeft = request.getWeekLeft() != null ? request.getWeekLeft() : period.getWeekLeft();
        BigDecimal debt = resolveDebt(request.getDebt() != null ? request.getDebt() : period.getDebt(), tuition,
                tuitionStatus);
        String note = request.getNote() != null ? request.getNote() : period.getNote();
        Boolean isEdittedFromSetting = hasTemplateOverride(periodSetting, grade, numberOfWeek, schoolYear, tuition);

        return new ResolvedPeriodValues(period.getStudent(), periodSetting, grade, numberOfWeek, weekLeft, schoolYear,
                tuition, tuitionStatus, enrollDate, estimateExpireDate, debt, note, periodStartWeek,
                timetableTemplate, isEdittedFromSetting, useStudyWeekStartDate);
    }

    @Transactional
    public ResPeriodDTO createPeriod(ReqCreatePeriodDTO request) {
        log.info(">>> Creating period: userUuid={}, periodSettingId={}, gradeId={}, schoolYear={}",
                request.getUserUuid(), request.getPeriodSettingId(), request.getGradeId(), request.getSchoolYear());
        ResolvedPeriodValues values = resolveCreateValues(request);

        Period period = Period.builder()
                .student(values.student())
                .periodSetting(values.periodSetting())
                .grade(values.grade())
                .numberOfWeek(values.numberOfWeek())
                .weekLeft(values.weekLeft())
                .schoolYear(values.schoolYear())
                .tuition(values.tuition())
                .tuitionStatus(values.tuitionStatus())
                .enrollDate(values.enrollDate())
                .estimateExpireDate(values.estimateExpireDate())
                .debt(values.debt())
                .note(values.note())
                .periodStartWeek(values.periodStartWeek())
                .timetableTemplate(values.timetableTemplate())
                .isEdittedFromSetting(values.isEdittedFromSetting())
                .useStudyWeekStartDate(values.useStudyWeekStartDate())
                .build();

        Period savedPeriod = periodRepository.save(period);
        log.info(">>> Period created successfully: id={}, studentId={}, gradeId={}, schoolYear={}", savedPeriod.getId(),
                savedPeriod.getStudent().getId(), savedPeriod.getGrade().getId(), savedPeriod.getSchoolYear());
        studentService.initializeFirstEnrollDateIfAbsent(savedPeriod.getStudent().getId(), savedPeriod.getEnrollDate());
        log.debug(">>> Triggering SID counter update from period create: periodId={}, studentId={}, gradeId={}, schoolYear={}",
                savedPeriod.getId(), savedPeriod.getStudent().getId(), savedPeriod.getGrade().getId(),
                savedPeriod.getSchoolYear());
        studentService.updateSidCounterForStudentPeriodIfNeeded(savedPeriod.getStudent().getId(), savedPeriod.getGrade(),
                savedPeriod.getSchoolYear());
        refreshStudentDebt(savedPeriod.getStudent().getId());
        return convertToDTO(savedPeriod);
    }

    @Transactional(readOnly = true)
    public List<ResPeriodDTO> fetchAllPeriods() {
        log.debug(">>> Fetching all periods");
        return periodRepository.findAll().stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional
    public int decreaseWeekLeftForActivePeriodsWithHeldLessons(LocalDate currentDate) {
        log.info(">>> Decreasing weekLeft for active periods with held lessons: currentDate={}", currentDate);
        StudyWeek currentStudyWeek = studyWeekRepository
                .findFirstByStartDateLessThanEqualAndEndDateGreaterThanEqualOrderByStartDateDescWeekNumberDesc(
                        currentDate, currentDate)
                .orElse(null);
        if (currentStudyWeek == null) {
            log.warn(">>> Cannot decrease period weekLeft because no study week contains date={}", currentDate);
            return 0;
        }

        Set<Long> heldLessonGradeIds = lessonRepository.findHeldLessonGradeIdsByStudyWeekId(currentStudyWeek.getId());
        if (heldLessonGradeIds.isEmpty()) {
            log.info(">>> No held lessons found for study week: studyWeekId={}, weekNumber={}, schoolYear={}",
                    currentStudyWeek.getId(), currentStudyWeek.getWeekNumber(), currentStudyWeek.getSchoolYear());
            return 0;
        }

        List<Period> periodsToUpdate = periodRepository
                .findActivePeriodsForWeek(currentStudyWeek.getSchoolYear(), currentStudyWeek.getWeekNumber()).stream()
                .filter(period -> heldLessonGradeIds.contains(period.getGrade().getId()))
                .toList();

        for (Period period : periodsToUpdate) {
            period.setWeekLeft(period.getWeekLeft() - 1);
        }
        periodRepository.saveAll(periodsToUpdate);

        log.info(">>> Decreased weekLeft for active periods: studyWeekId={}, weekNumber={}, schoolYear={}, updatedCount={}",
                currentStudyWeek.getId(), currentStudyWeek.getWeekNumber(), currentStudyWeek.getSchoolYear(),
                periodsToUpdate.size());
        return periodsToUpdate.size();
    }

    @Transactional(readOnly = true)
    public ResPeriodDTO fetchPeriodById(UUID id) {
        log.debug(">>> Fetching period by id: id={}", id);
        Period period = periodRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Period with id " + id + " does not exist"));
        return convertToDTO(period);
    }

    @Transactional
    public ResPeriodDTO updatePeriod(UUID id, ReqUpdatePeriodDTO request) {
        log.info(">>> Updating period: id={}", id);
        Period period = periodRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Period with id " + id + " does not exist"));
        ResolvedPeriodValues values = resolveUpdateValues(period, request);

        period.setPeriodSetting(values.periodSetting());
        period.setGrade(values.grade());
        period.setNumberOfWeek(values.numberOfWeek());
        period.setWeekLeft(values.weekLeft());
        period.setSchoolYear(values.schoolYear());
        period.setTuition(values.tuition());
        period.setTuitionStatus(values.tuitionStatus());
        period.setEnrollDate(values.enrollDate());
        period.setEstimateExpireDate(values.estimateExpireDate());
        period.setDebt(values.debt());
        period.setNote(values.note());
        period.setPeriodStartWeek(values.periodStartWeek());
        period.setTimetableTemplate(values.timetableTemplate());
        period.setIsEdittedFromSetting(values.isEdittedFromSetting());
        period.setUseStudyWeekStartDate(values.useStudyWeekStartDate());

        Period savedPeriod = periodRepository.save(period);
        log.info(">>> Period updated successfully: id={}, studentId={}, gradeId={}, schoolYear={}", savedPeriod.getId(),
                savedPeriod.getStudent().getId(), savedPeriod.getGrade().getId(), savedPeriod.getSchoolYear());
        log.debug(">>> Triggering SID counter update from period update: periodId={}, studentId={}, gradeId={}, schoolYear={}",
                savedPeriod.getId(), savedPeriod.getStudent().getId(), savedPeriod.getGrade().getId(),
                savedPeriod.getSchoolYear());
        studentService.updateSidCounterForStudentPeriodIfNeeded(savedPeriod.getStudent().getId(), savedPeriod.getGrade(),
                savedPeriod.getSchoolYear());
        refreshStudentDebt(savedPeriod.getStudent().getId());
        return convertToDTO(savedPeriod);
    }

    @Transactional
    public void deletePeriod(UUID id) {
        log.info(">>> Deleting period: id={}", id);
        Period period = periodRepository.findById(id)
                .orElseThrow(() -> new IdInvalidException("Period with id " + id + " does not exist"));
        UUID studentId = period.getStudent().getId();
        periodRepository.delete(period);
        log.info(">>> Period deleted successfully: id={}, studentId={}", id, studentId);
        refreshStudentDebt(studentId);
    }
}
