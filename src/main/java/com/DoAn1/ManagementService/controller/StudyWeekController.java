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

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateStudyWeekDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateStudyWeekDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResStudyWeekDTO;
import com.DoAn1.ManagementService.service.StudyWeekService;
import com.DoAn1.ManagementService.util.annotation.ApiMessage;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/management/v1/study-weeks")
public class StudyWeekController {
    private final StudyWeekService studyWeekService;

    public StudyWeekController(StudyWeekService studyWeekService) {
        this.studyWeekService = studyWeekService;
    }

    @GetMapping
    @ApiMessage("Lay danh sach study weeks")
    public ResponseEntity<List<ResStudyWeekDTO>> getAllStudyWeeks() {
        return ResponseEntity.ok(studyWeekService.fetchAllStudyWeeks());
    }

    @GetMapping("/{id}")
    @ApiMessage("Lay chi tiet study week")
    public ResponseEntity<ResStudyWeekDTO> getStudyWeekById(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(studyWeekService.fetchStudyWeekById(id));
    }

    @PostMapping
    @ApiMessage("Tao study week")
    public ResponseEntity<ResStudyWeekDTO> createStudyWeek(@Valid @RequestBody ReqCreateStudyWeekDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studyWeekService.createStudyWeek(request));
    }

    @PutMapping("/{id}")
    @ApiMessage("Cap nhat study week")
    public ResponseEntity<ResStudyWeekDTO> updateStudyWeek(@PathVariable("id") UUID id,
            @Valid @RequestBody ReqUpdateStudyWeekDTO request) {
        return ResponseEntity.ok(studyWeekService.updateStudyWeek(id, request));
    }

    @DeleteMapping("/{id}")
    @ApiMessage("Xoa study week")
    public ResponseEntity<Void> deleteStudyWeek(@PathVariable("id") UUID id) {
        studyWeekService.deleteStudyWeek(id);
        return ResponseEntity.noContent().build();
    }
}
