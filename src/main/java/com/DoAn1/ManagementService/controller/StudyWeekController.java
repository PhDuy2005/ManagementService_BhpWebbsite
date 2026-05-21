package com.DoAn1.ManagementService.controller;

import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateStudyWeekDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateStudyWeekDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResStudyWeekDTO;
import com.DoAn1.ManagementService.service.StudyWeekService;
import com.DoAn1.ManagementService.util.annotation.ApiMessage;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/study-weeks")
public class StudyWeekController {
    private static final Logger log = LoggerFactory.getLogger(StudyWeekController.class);

    private final StudyWeekService studyWeekService;

    public StudyWeekController(StudyWeekService studyWeekService) {
        this.studyWeekService = studyWeekService;
    }

    @GetMapping
    @ApiMessage("Lay danh sach study weeks")
    public ResponseEntity<List<ResStudyWeekDTO>> getAllStudyWeeks() {
        log.info(">>> StudyWeekController.getAllStudyWeeks called");
        return ResponseEntity.ok(studyWeekService.fetchAllStudyWeeks());
    }

    @GetMapping("/{id}")
    @ApiMessage("Lay chi tiet study week")
    public ResponseEntity<ResStudyWeekDTO> getStudyWeekById(@PathVariable("id") UUID id) {
        log.info(">>> StudyWeekController.getStudyWeekById called: studyWeekId={}", id);
        return ResponseEntity.ok(studyWeekService.fetchStudyWeekById(id));
    }

    @PostMapping
    @ApiMessage("Tao study week")
    public ResponseEntity<ResStudyWeekDTO> createStudyWeek(@Valid @RequestBody ReqCreateStudyWeekDTO request) {
        log.info(">>> StudyWeekController.createStudyWeek called: schoolYear={}, requestedWeekNumber={}, startDate={}, endDate={}",
                request.getSchoolYear(), request.getWeekNumber(), request.getStartDate(), request.getEndDate());
        return ResponseEntity.status(HttpStatus.CREATED).body(studyWeekService.createStudyWeek(request));
    }

    @PutMapping("/{id}")
    @ApiMessage("Cap nhat study week")
    public ResponseEntity<ResStudyWeekDTO> updateStudyWeek(@PathVariable("id") UUID id,
            @Valid @RequestBody ReqUpdateStudyWeekDTO request) {
        log.info(">>> StudyWeekController.updateStudyWeek called: studyWeekId={}", id);
        return ResponseEntity.ok(studyWeekService.updateStudyWeek(id, request));
    }

    @DeleteMapping("/{id}")
    @ApiMessage("Xoa study week")
    public ResponseEntity<Void> deleteStudyWeek(@PathVariable("id") UUID id) {
        log.info(">>> StudyWeekController.deleteStudyWeek called: studyWeekId={}", id);
        studyWeekService.deleteStudyWeek(id);
        return ResponseEntity.noContent().build();
    }
}
