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

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateLearningFileDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateLearningFileDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResLearningFileDTO;
import com.DoAn1.ManagementService.service.LearningFileService;
import com.DoAn1.ManagementService.util.annotation.ApiMessage;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/management/v1/learning-files")
public class LearningFileController {
    private final LearningFileService learningFileService;

    public LearningFileController(LearningFileService learningFileService) {
        this.learningFileService = learningFileService;
    }

    @GetMapping
    @ApiMessage("Lay danh sach learning files")
    public ResponseEntity<List<ResLearningFileDTO>> getAllLearningFiles() {
        return ResponseEntity.ok(learningFileService.fetchAllLearningFiles());
    }

    @GetMapping("/{id}")
    @ApiMessage("Lay chi tiet learning file")
    public ResponseEntity<ResLearningFileDTO> getLearningFileById(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(learningFileService.fetchLearningFileById(id));
    }

    @PostMapping
    @ApiMessage("Tao learning file")
    public ResponseEntity<ResLearningFileDTO> createLearningFile(@Valid @RequestBody ReqCreateLearningFileDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(learningFileService.createLearningFile(request));
    }

    @PutMapping("/{id}")
    @ApiMessage("Cap nhat learning file")
    public ResponseEntity<ResLearningFileDTO> updateLearningFile(@PathVariable("id") UUID id,
            @Valid @RequestBody ReqUpdateLearningFileDTO request) {
        return ResponseEntity.ok(learningFileService.updateLearningFile(id, request));
    }

    @DeleteMapping("/{id}")
    @ApiMessage("Xoa learning file")
    public ResponseEntity<Void> deleteLearningFile(@PathVariable("id") UUID id) {
        learningFileService.deleteLearningFile(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/student/{userUuid}")
    @ApiMessage("Lay learning files hoc sinh duoc phep xem")
    public ResponseEntity<List<ResLearningFileDTO>> getAvailableLearningFilesForStudent(
            @PathVariable("userUuid") UUID userUuid) {
        return ResponseEntity.ok(learningFileService.fetchAvailableLearningFilesForStudent(userUuid));
    }
}
