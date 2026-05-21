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

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateLessonDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateLessonDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResLessonDTO;
import com.DoAn1.ManagementService.service.LessonService;
import com.DoAn1.ManagementService.util.annotation.ApiMessage;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/management/v1/lessons")
public class LessonController {
    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @GetMapping
    @ApiMessage("Lay danh sach lessons")
    public ResponseEntity<List<ResLessonDTO>> getAllLessons() {
        return ResponseEntity.ok(lessonService.fetchAllLessons());
    }

    @GetMapping("/{id}")
    @ApiMessage("Lay chi tiet lesson")
    public ResponseEntity<ResLessonDTO> getLessonById(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(lessonService.fetchLessonById(id));
    }

    @PostMapping
    @ApiMessage("Tao lesson")
    public ResponseEntity<ResLessonDTO> createLesson(@Valid @RequestBody ReqCreateLessonDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(lessonService.createLesson(request));
    }

    @PutMapping("/{id}")
    @ApiMessage("Cap nhat lesson")
    public ResponseEntity<ResLessonDTO> updateLesson(@PathVariable("id") UUID id,
            @Valid @RequestBody ReqUpdateLessonDTO request) {
        return ResponseEntity.ok(lessonService.updateLesson(id, request));
    }

    @DeleteMapping("/{id}")
    @ApiMessage("Xoa lesson")
    public ResponseEntity<Void> deleteLesson(@PathVariable("id") UUID id) {
        lessonService.deleteLesson(id);
        return ResponseEntity.noContent().build();
    }
}
