package com.DoAn1.ManagementService.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.DoAn1.ManagementService.domain.responseDTO.ResStudyWeekDTO;
import com.DoAn1.ManagementService.domain.table.StudyWeek;
import com.DoAn1.ManagementService.repository.AttendanceRepository;
import com.DoAn1.ManagementService.repository.LessonEmployeeAssignmentRepository;
import com.DoAn1.ManagementService.repository.LessonRepository;
import com.DoAn1.ManagementService.repository.RecordAttendanceRepository;
import com.DoAn1.ManagementService.repository.StudyWeekRepository;
import com.DoAn1.ManagementService.repository.TimetableTemplateRepository;

class StudyWeekServiceTest {

    @Test
    void ensureNextTwoStudyWeeksCreatesMissingWeeksFromCurrentWeekEndDate() {
        StudyWeekRepository studyWeekRepository = mock(StudyWeekRepository.class);
        TimetableTemplateRepository timetableTemplateRepository = mock(TimetableTemplateRepository.class);
        StudyWeekService studyWeekService = new StudyWeekService(
                studyWeekRepository,
                timetableTemplateRepository,
                mock(LessonRepository.class),
                mock(LessonEmployeeAssignmentRepository.class),
                mock(AttendanceRepository.class),
                mock(RecordAttendanceRepository.class),
                mock(EmployeeRATemplateService.class));

        StudyWeek currentStudyWeek = StudyWeek.builder()
                .weekNumber(1)
                .schoolYear(2027)
                .startDate(LocalDate.of(2026, 5, 31))
                .endDate(LocalDate.of(2026, 6, 6))
                .build();
        when(studyWeekRepository
                .findFirstByStartDateLessThanEqualAndEndDateGreaterThanEqualOrderByStartDateDescWeekNumberDesc(
                        LocalDate.of(2026, 6, 6), LocalDate.of(2026, 6, 6)))
                .thenReturn(Optional.of(currentStudyWeek));
        when(studyWeekRepository.existsByWeekNumberAndSchoolYear(2, 2027)).thenReturn(false);
        when(studyWeekRepository.existsByWeekNumberAndSchoolYear(3, 2027)).thenReturn(false);
        when(studyWeekRepository.findByWeekNumberAndSchoolYear(2, 2027)).thenReturn(Optional.empty());
        when(studyWeekRepository.findByWeekNumberAndSchoolYear(3, 2027)).thenReturn(Optional.empty());
        when(timetableTemplateRepository.findBySchoolYearAndActiveTrueAndApplyFromLessThanEqual(any(), any()))
                .thenReturn(List.of());
        when(studyWeekRepository.save(any(StudyWeek.class))).thenAnswer(invocation -> invocation.getArgument(0));

        List<ResStudyWeekDTO> createdStudyWeeks = studyWeekService
                .ensureNextTwoStudyWeeks(LocalDate.of(2026, 6, 6));

        assertThat(createdStudyWeeks).hasSize(2);
        ArgumentCaptor<StudyWeek> studyWeekCaptor = ArgumentCaptor.forClass(StudyWeek.class);
        verify(studyWeekRepository, org.mockito.Mockito.times(2)).save(studyWeekCaptor.capture());
        assertThat(studyWeekCaptor.getAllValues())
                .extracting(StudyWeek::getWeekNumber, StudyWeek::getSchoolYear,
                        StudyWeek::getStartDate, StudyWeek::getEndDate)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple(2, 2027,
                                LocalDate.of(2026, 6, 7), LocalDate.of(2026, 6, 13)),
                        org.assertj.core.groups.Tuple.tuple(3, 2027,
                                LocalDate.of(2026, 6, 14), LocalDate.of(2026, 6, 20)));
    }
}
