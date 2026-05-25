package com.DoAn1.ManagementService.controller;

import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateAttendanceDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqBulkCreateAttendanceDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateAttendanceDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResAttendanceDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResBulkAttendanceDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResLessonAttendanceCandidateDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResAttendanceWeeklyLessonGroupedDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResAttendanceWeeklySummaryDTO;
import com.DoAn1.ManagementService.service.AttendanceService;
import com.DoAn1.ManagementService.util.annotation.ApiMessage;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/attendances")
public class AttendanceController {
    private static final Logger log = LoggerFactory.getLogger(AttendanceController.class);
    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping
    @ApiMessage("Lay danh sach attendance")
    public ResponseEntity<List<ResAttendanceDTO>> getAllAttendances() {
        log.info(">>> AttendanceController.getAllAttendances called");
        return ResponseEntity.ok(attendanceService.fetchAllAttendances());
    }

    @GetMapping("/{id}")
    @ApiMessage("Lay chi tiet attendance")
    public ResponseEntity<ResAttendanceDTO> getAttendanceById(@PathVariable("id") UUID id) {
        log.info(">>> AttendanceController.getAttendanceById called: id={}", id);
        return ResponseEntity.ok(attendanceService.fetchAttendanceById(id));
    }

    @PostMapping
    @ApiMessage("Tao attendance")
    public ResponseEntity<ResAttendanceDTO> createAttendance(@Valid @RequestBody ReqCreateAttendanceDTO request) {
        log.info(">>> AttendanceController.createAttendance called: userUuid={}, lessonUuid={}", request.getUserUuid(),
                request.getLessonUuid());
        return ResponseEntity.status(HttpStatus.CREATED).body(attendanceService.createAttendance(request));
    }

    @PostMapping("/bulk")
    @ApiMessage("Tao attendance cho nhieu hoc sinh cung luc")
    public ResponseEntity<ResBulkAttendanceDTO> createBulkAttendance(
            @Valid @RequestBody ReqBulkCreateAttendanceDTO request) {
        log.info(">>> AttendanceController.createBulkAttendance called: lessonUuid={}", request.getLessonUuid());
        return ResponseEntity.status(HttpStatus.CREATED).body(attendanceService.createBulkAttendance(request));
    }

    @PutMapping("/{id}")
    @ApiMessage("Cap nhat attendance")
    public ResponseEntity<ResAttendanceDTO> updateAttendance(@PathVariable("id") UUID id,
            @Valid @RequestBody ReqUpdateAttendanceDTO request) {
        log.info(">>> AttendanceController.updateAttendance called: id={}", id);
        return ResponseEntity.ok(attendanceService.updateAttendance(id, request));
    }

    @DeleteMapping("/{id}")
    @ApiMessage("Xoa attendance")
    public ResponseEntity<Void> deleteAttendance(@PathVariable("id") UUID id) {
        log.info(">>> AttendanceController.deleteAttendance called: id={}", id);
        attendanceService.deleteAttendance(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/student/{userUuid}/weekly-summary")
    @ApiMessage("Thong ke di hoc nghi hoc cua hoc sinh theo tung tuan")
    public ResponseEntity<List<ResAttendanceWeeklySummaryDTO>> getWeeklyAttendanceSummary(
            @PathVariable("userUuid") UUID userUuid,
            @RequestParam("schoolYear") Integer schoolYear,
            @RequestParam(value = "weekNumber", required = false) Integer weekNumber) {
        log.info(">>> AttendanceController.getWeeklyAttendanceSummary called: userUuid={}, schoolYear={}, weekNumber={}",
                userUuid, schoolYear, weekNumber);
        return ResponseEntity.ok(attendanceService.fetchWeeklyAttendanceSummary(userUuid, schoolYear, weekNumber));
    }

    @GetMapping(value = "/weekly-summary/student", params = { "studentUuid", "schoolYear" })
    @ApiMessage("Thong ke di hoc nghi hoc cua hoc sinh theo tung tuan")
    public ResponseEntity<List<ResAttendanceWeeklySummaryDTO>> getWeeklyAttendanceSummaryByStudentUuid(
            @RequestParam("studentUuid") UUID studentUuid,
            @RequestParam("schoolYear") Integer schoolYear,
            @RequestParam(value = "weekNumber", required = false) Integer weekNumber) {
        log.info(">>> AttendanceController.getWeeklyAttendanceSummaryByStudentUuid called: studentUuid={}, schoolYear={}, weekNumber={}",
                studentUuid, schoolYear, weekNumber);
        return ResponseEntity.ok(attendanceService.fetchWeeklyAttendanceSummary(studentUuid, schoolYear, weekNumber));
    }

    @GetMapping("/student/{userUuid}/weekly-summary/range")
    @ApiMessage("Thong ke di hoc nghi hoc cua hoc sinh theo week range")
    public ResponseEntity<List<ResAttendanceWeeklySummaryDTO>> getWeeklyAttendanceSummaryByRange(
            @PathVariable("userUuid") UUID userUuid,
            @RequestParam("schoolYear") Integer schoolYear,
            @RequestParam("fromWeekNumber") Integer fromWeekNumber,
            @RequestParam("toWeekNumber") Integer toWeekNumber) {
        log.info(">>> AttendanceController.getWeeklyAttendanceSummaryByRange called: userUuid={}, schoolYear={}, fromWeekNumber={}, toWeekNumber={}",
                userUuid, schoolYear, fromWeekNumber, toWeekNumber);
        return ResponseEntity.ok(
                attendanceService.fetchWeeklyAttendanceSummaryByRange(userUuid, schoolYear, fromWeekNumber,
                        toWeekNumber));
    }

    @GetMapping(value = "/weekly-summary/student/range", params = { "studentUuid", "schoolYear", "fromWeekNumber",
            "toWeekNumber" })
    @ApiMessage("Thong ke di hoc nghi hoc cua hoc sinh theo week range")
    public ResponseEntity<List<ResAttendanceWeeklySummaryDTO>> getWeeklyAttendanceSummaryByRangeAndStudentUuid(
            @RequestParam("studentUuid") UUID studentUuid,
            @RequestParam("schoolYear") Integer schoolYear,
            @RequestParam("fromWeekNumber") Integer fromWeekNumber,
            @RequestParam("toWeekNumber") Integer toWeekNumber) {
        log.info(">>> AttendanceController.getWeeklyAttendanceSummaryByRangeAndStudentUuid called: studentUuid={}, schoolYear={}, fromWeekNumber={}, toWeekNumber={}",
                studentUuid, schoolYear, fromWeekNumber, toWeekNumber);
        return ResponseEntity.ok(
                attendanceService.fetchWeeklyAttendanceSummaryByRange(studentUuid, schoolYear, fromWeekNumber,
                        toWeekNumber));
    }

    @GetMapping("/weekly-summary")
    @ApiMessage("Thong ke attendance trong tuan cua tat ca hoc sinh")
    public ResponseEntity<List<ResAttendanceWeeklySummaryDTO>> getWeeklySummaryForAllStudents(
            @RequestParam("schoolYear") Integer schoolYear,
            @RequestParam("weekNumber") Integer weekNumber,
            @RequestParam(value = "gradeId", required = false) Long gradeId) {
        log.info(">>> AttendanceController.getWeeklySummaryForAllStudents called: schoolYear={}, weekNumber={}, gradeId={}",
                schoolYear, weekNumber, gradeId);
        return ResponseEntity.ok(attendanceService.fetchWeeklySummaryForAllStudents(schoolYear, weekNumber, gradeId));
    }

    @GetMapping("/weekly-summary/absent")
    @ApiMessage("Thong ke hoc sinh vang trong tuan")
    public ResponseEntity<List<ResAttendanceWeeklySummaryDTO>> getWeeklyAbsentOnlySummaryForAllStudents(
            @RequestParam("schoolYear") Integer schoolYear,
            @RequestParam("weekNumber") Integer weekNumber,
            @RequestParam(value = "gradeId", required = false) Long gradeId) {
        log.info(">>> AttendanceController.getWeeklyAbsentOnlySummaryForAllStudents called: schoolYear={}, weekNumber={}, gradeId={}",
                schoolYear, weekNumber, gradeId);
        return ResponseEntity
                .ok(attendanceService.fetchWeeklyAbsentOnlySummaryForAllStudents(schoolYear, weekNumber, gradeId));
    }

    @GetMapping("/lesson/{lessonUuid}/attendance-candidates")
    @ApiMessage("Lay danh sach hoc sinh con period hop le theo lesson de diem danh nhanh")
    public ResponseEntity<List<ResLessonAttendanceCandidateDTO>> getAttendanceCandidatesByLesson(
            @PathVariable("lessonUuid") UUID lessonUuid) {
        log.info(">>> AttendanceController.getAttendanceCandidatesByLesson called: lessonUuid={}", lessonUuid);
        return ResponseEntity.ok(attendanceService.fetchAttendanceCandidatesByLesson(lessonUuid));
    }

    @GetMapping("/weekly-summary/absent/export")
    @ApiMessage("Xuat bao cao hoc sinh vang trong tuan")
    public ResponseEntity<byte[]> exportWeeklyAbsentOnlySummaryForAllStudents(
            @RequestParam("schoolYear") Integer schoolYear,
            @RequestParam("weekNumber") Integer weekNumber,
            @RequestParam(value = "gradeId", required = false) Long gradeId) {
        log.info(">>> AttendanceController.exportWeeklyAbsentOnlySummaryForAllStudents called: schoolYear={}, weekNumber={}, gradeId={}",
                schoolYear, weekNumber, gradeId);
        byte[] fileBytes = attendanceService.exportWeeklyAbsentOnlySummaryForAllStudentsAsExcel(schoolYear,
                weekNumber, gradeId);
        String fileName = "attendance-weekly-absent-summary-" + schoolYear + "-week-" + weekNumber + ".xlsx";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(fileBytes);
    }

    @GetMapping("/weekly-lesson-summary")
    @ApiMessage("Thong ke lesson trong tuan nhom theo lesson type")
    public ResponseEntity<ResAttendanceWeeklyLessonGroupedDTO> getWeeklyLessonGroupedSummary(
            @RequestParam("schoolYear") Integer schoolYear,
            @RequestParam("weekNumber") Integer weekNumber,
            @RequestParam(value = "gradeId", required = false) Long gradeId) {
        log.info(">>> AttendanceController.getWeeklyLessonGroupedSummary called: schoolYear={}, weekNumber={}, gradeId={}",
                schoolYear, weekNumber, gradeId);
        return ResponseEntity.ok(attendanceService.fetchWeeklyLessonGroupedSummary(schoolYear, weekNumber, gradeId));
    }
}
