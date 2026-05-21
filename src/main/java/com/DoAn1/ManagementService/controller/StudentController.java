package com.DoAn1.ManagementService.controller;

import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.DoAn1.ManagementService.domain.requestDTO.ReqManagerCreateStudentDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqManagerUpdateStudentDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqStudentRegisterDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResultPaginationDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResStudentDTO;
import com.DoAn1.ManagementService.domain.table.enums.StudentStatus;
import com.DoAn1.ManagementService.service.StudentService;
import com.DoAn1.ManagementService.util.annotation.ApiMessage;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/management/v1")
public class StudentController {
    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping("/student/register")
    @ApiMessage("Hoc sinh dang ky nhan tu van")
    public ResponseEntity<ResStudentDTO> registerStudent(@Valid @RequestBody ReqStudentRegisterDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.registerStudent(request));
    }

    @PostMapping("/manager/student/register")
    @ApiMessage("Quan ly tao thong tin hoc sinh")
    public ResponseEntity<ResStudentDTO> createStudentByManager(
            @Valid @RequestBody ReqManagerCreateStudentDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.createStudentByManager(request));
    }

    @GetMapping(value = "/manager/students", params = { "studentStatus" })
    @ApiMessage("Lay danh sach hoc sinh theo status")
    public ResponseEntity<ResultPaginationDTO> getStudentsByStatus(
            @RequestParam("studentStatus") StudentStatus studentStatus,
            @RequestParam(value = "schoolYear", required = false) Integer schoolYear,
            Pageable pageable) {
        return ResponseEntity.ok(studentService.fetchStudentsByStatus(studentStatus, schoolYear, pageable));
    }

    @GetMapping(value = "/manager/student/register", params = { "studentID", "schoolYear" })
    @ApiMessage("Lay thong tin hoc sinh theo studentId va nam hoc")
    public ResponseEntity<ResStudentDTO> getStudentByStudentIdAndSchoolYear(
            @RequestParam("studentID") String studentId,
            @RequestParam("schoolYear") Integer schoolYear) {
        return ResponseEntity.ok(studentService.fetchStudentByStudentIdAndSchoolYear(studentId, schoolYear));
    }

    @GetMapping("/manager/student/register/{userUuid}")
    @ApiMessage("Lay thong tin hoc sinh theo user_uuid")
    public ResponseEntity<ResStudentDTO> getStudentByUuid(@PathVariable("userUuid") UUID userUuid) {
        return ResponseEntity.ok(studentService.fetchStudentByUuid(userUuid));
    }

    @PutMapping(value = "/manager/student/register", params = { "studentID", "schoolYear" })
    @ApiMessage("Cap nhat thong tin hoc sinh theo studentId va nam hoc")
    public ResponseEntity<ResStudentDTO> updateStudentByStudentIdAndSchoolYear(
            @RequestParam("studentID") String studentId,
            @RequestParam("schoolYear") Integer schoolYear,
            @Valid @RequestBody ReqManagerUpdateStudentDTO request) {
        return ResponseEntity.ok(studentService.updateStudentByStudentIdAndSchoolYear(studentId, schoolYear, request));
    }

    @PutMapping("/manager/student/register/{userUuid}")
    @ApiMessage("Cap nhat thong tin hoc sinh theo user_uuid")
    public ResponseEntity<ResStudentDTO> updateStudentByUuid(@PathVariable("userUuid") UUID userUuid,
            @Valid @RequestBody ReqManagerUpdateStudentDTO request) {
        return ResponseEntity.ok(studentService.updateStudentByUuid(userUuid, request));
    }
}
