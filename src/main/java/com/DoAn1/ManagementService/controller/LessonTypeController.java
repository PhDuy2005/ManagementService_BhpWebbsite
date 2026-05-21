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

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateLessonTypeDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateLessonTypeDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResLessonTypeDTO;
import com.DoAn1.ManagementService.service.LessonTypeService;
import com.DoAn1.ManagementService.util.annotation.ApiMessage;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/management/v1/lesson-types")
public class LessonTypeController {
    private final LessonTypeService lessonTypeService;

    public LessonTypeController(LessonTypeService lessonTypeService) {
        this.lessonTypeService = lessonTypeService;
    }

    @GetMapping
    @ApiMessage("Lay danh sach lesson types")
    public ResponseEntity<List<ResLessonTypeDTO>> getAllLessonTypes() {
        return ResponseEntity.ok(lessonTypeService.fetchAllLessonTypes());
    }

    @GetMapping("/{id}")
    @ApiMessage("Lay chi tiet lesson type")
    public ResponseEntity<ResLessonTypeDTO> getLessonTypeById(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(lessonTypeService.fetchLessonTypeById(id));
    }

    @PostMapping
    @ApiMessage("Tao lesson type")
    public ResponseEntity<ResLessonTypeDTO> createLessonType(@Valid @RequestBody ReqCreateLessonTypeDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(lessonTypeService.createLessonType(request));
    }

    @PutMapping("/{id}")
    @ApiMessage("Cap nhat lesson type")
    public ResponseEntity<ResLessonTypeDTO> updateLessonType(@PathVariable("id") UUID id,
            @Valid @RequestBody ReqUpdateLessonTypeDTO request) {
        return ResponseEntity.ok(lessonTypeService.updateLessonType(id, request));
    }

    @DeleteMapping("/{id}")
    @ApiMessage("Xoa lesson type")
    public ResponseEntity<Void> deleteLessonType(@PathVariable("id") UUID id) {
        lessonTypeService.deleteLessonType(id);
        return ResponseEntity.noContent().build();
    }
}
