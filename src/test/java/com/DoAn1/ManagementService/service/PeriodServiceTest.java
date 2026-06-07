package com.DoAn1.ManagementService.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.DoAn1.ManagementService.domain.table.Grade;
import com.DoAn1.ManagementService.domain.table.Period;
import com.DoAn1.ManagementService.domain.table.StudyWeek;
import com.DoAn1.ManagementService.domain.table.enums.TuitionStatus;
import com.DoAn1.ManagementService.repository.GradeRepository;
import com.DoAn1.ManagementService.repository.LessonRepository;
import com.DoAn1.ManagementService.repository.PeriodRepository;
import com.DoAn1.ManagementService.repository.StudentRepository;
import com.DoAn1.ManagementService.repository.StudyWeekRepository;

class PeriodServiceTest {

    @Test
    void decreaseWeekLeftForActivePeriodsWithHeldLessonsUpdatesOnlyPeriodsInHeldGrades() {
        PeriodRepository periodRepository = mock(PeriodRepository.class);
        StudyWeekRepository studyWeekRepository = mock(StudyWeekRepository.class);
        LessonRepository lessonRepository = mock(LessonRepository.class);
        PeriodService periodService = new PeriodService(
                periodRepository,
                mock(StudentRepository.class),
                mock(GradeRepository.class),
                studyWeekRepository,
                lessonRepository,
                mock(PeriodSettingService.class),
                mock(TimetableTemplateService.class),
                mock(StudentService.class));

        UUID studyWeekId = UUID.randomUUID();
        StudyWeek currentStudyWeek = StudyWeek.builder()
                .id(studyWeekId)
                .weekNumber(1)
                .schoolYear(2027)
                .startDate(LocalDate.of(2026, 5, 31))
                .endDate(LocalDate.of(2026, 6, 6))
                .build();
        Grade heldGrade = Grade.builder().id(10L).name("Grade 10").build();
        Grade idleGrade = Grade.builder().id(11L).name("Grade 11").build();
        Period heldGradePeriod = buildPeriod(heldGrade, 4);
        Period idleGradePeriod = buildPeriod(idleGrade, 4);

        when(studyWeekRepository
                .findFirstByStartDateLessThanEqualAndEndDateGreaterThanEqualOrderByStartDateDescWeekNumberDesc(
                        LocalDate.of(2026, 6, 6), LocalDate.of(2026, 6, 6)))
                .thenReturn(Optional.of(currentStudyWeek));
        when(lessonRepository.findHeldLessonGradeIdsByStudyWeekId(studyWeekId)).thenReturn(Set.of(10L));
        when(periodRepository.findActivePeriodsForWeek(2027, 1))
                .thenReturn(List.of(heldGradePeriod, idleGradePeriod));

        int updatedCount = periodService.decreaseWeekLeftForActivePeriodsWithHeldLessons(LocalDate.of(2026, 6, 6));

        assertThat(updatedCount).isEqualTo(1);
        assertThat(heldGradePeriod.getWeekLeft()).isEqualTo(3);
        assertThat(idleGradePeriod.getWeekLeft()).isEqualTo(4);
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Period>> periodsCaptor = ArgumentCaptor.forClass(List.class);
        verify(periodRepository).saveAll(periodsCaptor.capture());
        assertThat(periodsCaptor.getValue()).containsExactly(heldGradePeriod);
    }

    private Period buildPeriod(Grade grade, Integer weekLeft) {
        return Period.builder()
                .grade(grade)
                .weekLeft(weekLeft)
                .numberOfWeek(12)
                .schoolYear(2027)
                .tuition(BigDecimal.ZERO)
                .tuitionStatus(TuitionStatus.PAID)
                .enrollDate(LocalDate.of(2026, 5, 31))
                .estimateExpireDate(LocalDate.of(2026, 8, 22))
                .debt(BigDecimal.ZERO)
                .periodStartWeek(1)
                .isEdittedFromSetting(false)
                .useStudyWeekStartDate(true)
                .build();
    }
}
