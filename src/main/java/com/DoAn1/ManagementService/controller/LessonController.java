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

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateLessonDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateLessonStatusDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateLessonDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResLessonDTO;
import com.DoAn1.ManagementService.service.LessonService;
import com.DoAn1.ManagementService.util.annotation.ApiMessage;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/lessons")
public class LessonController {
    private static final Logger log = LoggerFactory.getLogger(LessonController.class);
    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @GetMapping
    @ApiMessage("Lay danh sach lessons")
    public ResponseEntity<List<ResLessonDTO>> getAllLessons() {
        log.info(">>> LessonController.getAllLessons called");
        return ResponseEntity.ok(lessonService.fetchAllLessons());
    }

    @GetMapping("/{id}")
    @ApiMessage("Lay chi tiet lesson")
    public ResponseEntity<ResLessonDTO> getLessonById(@PathVariable("id") UUID id) {
        log.info(">>> LessonController.getLessonById called: id={}", id);
        return ResponseEntity.ok(lessonService.fetchLessonById(id));
    }

    @PostMapping
    @ApiMessage("Tao lesson")
    public ResponseEntity<ResLessonDTO> createLesson(@Valid @RequestBody ReqCreateLessonDTO request) {
        log.info(">>> LessonController.createLesson called: studyWeekId={}, lessonTypeId={}, gradeId={}, lessonDate={}, lessonStartTime={}",
                request.getStudyWeekId(), request.getLessonTypeId(), request.getGradeId(), request.getLessonDate(),
                request.getLessonStartTime());
        return ResponseEntity.status(HttpStatus.CREATED).body(lessonService.createLesson(request));
    }

    @PutMapping("/{id}")
    @ApiMessage("Cap nhat lesson")
    public ResponseEntity<ResLessonDTO> updateLesson(@PathVariable("id") UUID id,
            @Valid @RequestBody ReqUpdateLessonDTO request) {
        log.info(">>> LessonController.updateLesson called: id={}", id);
        return ResponseEntity.ok(lessonService.updateLesson(id, request));
    }

    @PutMapping("/{id}/status")
    @ApiMessage("Cap nhat trang thai lesson thu cong")
    public ResponseEntity<ResLessonDTO> updateLessonStatus(@PathVariable("id") UUID id,
            @Valid @RequestBody ReqUpdateLessonStatusDTO request) {
        log.info(">>> LessonController.updateLessonStatus called: id={}, lessonStatus={}", id,
                request.getLessonStatus());
        return ResponseEntity.ok(lessonService.updateLessonStatus(id, request));
    }

    @DeleteMapping("/{id}")
    @ApiMessage("Xoa lesson")
    public ResponseEntity<Void> deleteLesson(@PathVariable("id") UUID id) {
        log.info(">>> LessonController.deleteLesson called: id={}", id);
        lessonService.deleteLesson(id);
        return ResponseEntity.noContent().build();
    }
}
