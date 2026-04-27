package com.DoAn1.ManagementService.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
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
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateAttendanceDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResAttendanceDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResAttendanceWeeklySummaryDTO;
import com.DoAn1.ManagementService.service.AttendanceService;
import com.DoAn1.ManagementService.util.annotation.ApiMessage;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/attendances")
public class AttendanceController {
    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping
    @ApiMessage("Lay danh sach attendance")
    public ResponseEntity<List<ResAttendanceDTO>> getAllAttendances() {
        return ResponseEntity.ok(attendanceService.fetchAllAttendances());
    }

    @GetMapping("/{id}")
    @ApiMessage("Lay chi tiet attendance")
    public ResponseEntity<ResAttendanceDTO> getAttendanceById(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(attendanceService.fetchAttendanceById(id));
    }

    @PostMapping
    @ApiMessage("Tao attendance")
    public ResponseEntity<ResAttendanceDTO> createAttendance(@Valid @RequestBody ReqCreateAttendanceDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(attendanceService.createAttendance(request));
    }

    @PutMapping("/{id}")
    @ApiMessage("Cap nhat attendance")
    public ResponseEntity<ResAttendanceDTO> updateAttendance(@PathVariable("id") UUID id,
            @Valid @RequestBody ReqUpdateAttendanceDTO request) {
        return ResponseEntity.ok(attendanceService.updateAttendance(id, request));
    }

    @DeleteMapping("/{id}")
    @ApiMessage("Xoa attendance")
    public ResponseEntity<Void> deleteAttendance(@PathVariable("id") UUID id) {
        attendanceService.deleteAttendance(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/student/{userUuid}/weekly-summary")
    @ApiMessage("Thong ke di hoc nghi hoc cua hoc sinh theo tung tuan")
    public ResponseEntity<List<ResAttendanceWeeklySummaryDTO>> getWeeklyAttendanceSummary(
            @PathVariable("userUuid") UUID userUuid,
            @RequestParam("schoolYear") Integer schoolYear,
            @RequestParam(value = "weekNumber", required = false) Integer weekNumber) {
        return ResponseEntity.ok(attendanceService.fetchWeeklyAttendanceSummary(userUuid, schoolYear, weekNumber));
    }

    @GetMapping("/student/{userUuid}/weekly-summary/range")
    @ApiMessage("Thong ke di hoc nghi hoc cua hoc sinh theo week range")
    public ResponseEntity<List<ResAttendanceWeeklySummaryDTO>> getWeeklyAttendanceSummaryByRange(
            @PathVariable("userUuid") UUID userUuid,
            @RequestParam("schoolYear") Integer schoolYear,
            @RequestParam("fromWeekNumber") Integer fromWeekNumber,
            @RequestParam("toWeekNumber") Integer toWeekNumber) {
        return ResponseEntity.ok(
                attendanceService.fetchWeeklyAttendanceSummaryByRange(userUuid, schoolYear, fromWeekNumber,
                        toWeekNumber));
    }
}
