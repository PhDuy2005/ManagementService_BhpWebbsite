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

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateRecordAttendanceDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateRecordAttendanceDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResRecordAttendanceDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResRecordAttendanceWeeklySummaryDTO;
import com.DoAn1.ManagementService.service.RecordAttendanceService;
import com.DoAn1.ManagementService.util.annotation.ApiMessage;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/record-attendances")
public class RecordAttendanceController {
    private static final Logger log = LoggerFactory.getLogger(RecordAttendanceController.class);
    private final RecordAttendanceService recordAttendanceService;

    public RecordAttendanceController(RecordAttendanceService recordAttendanceService) {
        this.recordAttendanceService = recordAttendanceService;
    }

    @GetMapping
    @ApiMessage("Lay danh sach record attendance")
    public ResponseEntity<List<ResRecordAttendanceDTO>> getAllRecordAttendances() {
        log.info(">>> RecordAttendanceController.getAllRecordAttendances called");
        return ResponseEntity.ok(recordAttendanceService.fetchAllRecordAttendances());
    }

    @GetMapping("/{id}")
    @ApiMessage("Lay chi tiet record attendance")
    public ResponseEntity<ResRecordAttendanceDTO> getRecordAttendanceById(@PathVariable("id") UUID id) {
        log.info(">>> RecordAttendanceController.getRecordAttendanceById called: id={}", id);
        return ResponseEntity.ok(recordAttendanceService.fetchRecordAttendanceById(id));
    }

    @PostMapping
    @ApiMessage("Tao record attendance")
    public ResponseEntity<ResRecordAttendanceDTO> createRecordAttendance(
            @Valid @RequestBody ReqCreateRecordAttendanceDTO request) {
        log.info(">>> RecordAttendanceController.createRecordAttendance called: userUuid={}, lessonUuid={}",
                request.getUserUuid(), request.getLessonUuid());
        return ResponseEntity.status(HttpStatus.CREATED).body(recordAttendanceService.createRecordAttendance(request));
    }

    @PutMapping("/{id}")
    @ApiMessage("Cap nhat record attendance")
    public ResponseEntity<ResRecordAttendanceDTO> updateRecordAttendance(@PathVariable("id") UUID id,
            @Valid @RequestBody ReqUpdateRecordAttendanceDTO request) {
        log.info(">>> RecordAttendanceController.updateRecordAttendance called: id={}", id);
        return ResponseEntity.ok(recordAttendanceService.updateRecordAttendance(id, request));
    }

    @DeleteMapping("/{id}")
    @ApiMessage("Xoa record attendance")
    public ResponseEntity<Void> deleteRecordAttendance(@PathVariable("id") UUID id) {
        log.info(">>> RecordAttendanceController.deleteRecordAttendance called: id={}", id);
        recordAttendanceService.deleteRecordAttendance(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/{userUuid}/weekly-summary")
    @ApiMessage("Thong ke record attendance theo tuan cho tung user")
    public ResponseEntity<ResRecordAttendanceWeeklySummaryDTO> getWeeklySummaryByUser(
            @PathVariable("userUuid") UUID userUuid,
            @RequestParam("schoolYear") Integer schoolYear,
            @RequestParam("weekNumber") Integer weekNumber) {
        log.info(">>> RecordAttendanceController.getWeeklySummaryByUser called: userUuid={}, schoolYear={}, weekNumber={}",
                userUuid, schoolYear, weekNumber);
        return ResponseEntity.ok(recordAttendanceService.fetchWeeklySummaryByUser(userUuid, schoolYear, weekNumber));
    }

    @GetMapping("/weekly-summary")
    @ApiMessage("Thong ke record attendance theo tuan cho toan bo user khong phai student")
    public ResponseEntity<List<ResRecordAttendanceWeeklySummaryDTO>> getWeeklySummaryForAllNonStudents(
            @RequestParam("schoolYear") Integer schoolYear,
            @RequestParam("weekNumber") Integer weekNumber) {
        log.info(">>> RecordAttendanceController.getWeeklySummaryForAllNonStudents called: schoolYear={}, weekNumber={}",
                schoolYear, weekNumber);
        return ResponseEntity.ok(recordAttendanceService.fetchWeeklySummaryForAllNonStudents(schoolYear, weekNumber));
    }

    @GetMapping("/weekly-summary/export")
    @ApiMessage("Xuat bao cao cham cong theo tuan cho toan bo user khong phai student")
    public ResponseEntity<byte[]> exportWeeklySummaryForAllNonStudents(
            @RequestParam("schoolYear") Integer schoolYear,
            @RequestParam("weekNumber") Integer weekNumber) {
        log.info(">>> RecordAttendanceController.exportWeeklySummaryForAllNonStudents called: schoolYear={}, weekNumber={}",
                schoolYear, weekNumber);
        byte[] fileBytes = recordAttendanceService.exportWeeklySummaryForAllNonStudentsAsExcel(schoolYear, weekNumber);
        String fileName = "record-attendance-weekly-summary-" + schoolYear + "-week-" + weekNumber + ".xlsx";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(fileBytes);
    }
}
