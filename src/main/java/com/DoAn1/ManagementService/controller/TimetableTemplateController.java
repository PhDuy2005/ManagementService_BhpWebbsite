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
import org.springframework.web.bind.annotation.RestController;

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateTimetableTemplateDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateTimetableTemplateDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResStudentTimetableTemplateDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResTimetableTemplateDTO;
import com.DoAn1.ManagementService.service.TimetableTemplateService;
import com.DoAn1.ManagementService.util.annotation.ApiMessage;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/management/v1/timetable-templates")
public class TimetableTemplateController {
    private final TimetableTemplateService timetableTemplateService;

    public TimetableTemplateController(TimetableTemplateService timetableTemplateService) {
        this.timetableTemplateService = timetableTemplateService;
    }

    @GetMapping
    @ApiMessage("Lay danh sach timetable templates")
    public ResponseEntity<List<ResTimetableTemplateDTO>> getAllTimetableTemplates() {
        return ResponseEntity.ok(timetableTemplateService.fetchAllTimetableTemplates());
    }

    @GetMapping("/{id}")
    @ApiMessage("Lay chi tiet timetable template")
    public ResponseEntity<ResTimetableTemplateDTO> getTimetableTemplateById(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(timetableTemplateService.fetchTimetableTemplateById(id));
    }

    @GetMapping("/grade-id/{gradeId}")
    @ApiMessage("Lay timetable template hien hanh theo grade id")
    public ResponseEntity<ResTimetableTemplateDTO> getCurrentTimetableTemplateByGradeId(
            @PathVariable("gradeId") Long gradeId) {
        return ResponseEntity.ok(timetableTemplateService.fetchCurrentTimetableTemplateByGradeId(gradeId));
    }

    @GetMapping("/grade-name/{gradeName}")
    @ApiMessage("Lay timetable template hien hanh theo grade name")
    public ResponseEntity<ResTimetableTemplateDTO> getCurrentTimetableTemplateByGradeName(
            @PathVariable("gradeName") String gradeName) {
        return ResponseEntity.ok(timetableTemplateService.fetchCurrentTimetableTemplateByGradeName(gradeName));
    }

    @GetMapping("/student/me")
    @ApiMessage("Lay timetable template hien hanh theo cac grade cua hoc sinh hien tai")
    public ResponseEntity<List<ResStudentTimetableTemplateDTO>> getCurrentTimetableTemplatesForCurrentStudent() {
        return ResponseEntity.ok(timetableTemplateService.fetchCurrentTimetableTemplatesForCurrentStudent());
    }

    @PostMapping
    @ApiMessage("Tao timetable template")
    public ResponseEntity<ResTimetableTemplateDTO> createTimetableTemplate(
            @Valid @RequestBody ReqCreateTimetableTemplateDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(timetableTemplateService.createTimetableTemplate(request));
    }

    @PutMapping("/{id}")
    @ApiMessage("Cap nhat timetable template")
    public ResponseEntity<ResTimetableTemplateDTO> updateTimetableTemplate(@PathVariable("id") UUID id,
            @Valid @RequestBody ReqUpdateTimetableTemplateDTO request) {
        return ResponseEntity.ok(timetableTemplateService.updateTimetableTemplate(id, request));
    }

    @DeleteMapping("/{id}")
    @ApiMessage("Xoa timetable template")
    public ResponseEntity<Void> deleteTimetableTemplate(@PathVariable("id") UUID id) {
        timetableTemplateService.deleteTimetableTemplate(id);
        return ResponseEntity.noContent().build();
    }
}
