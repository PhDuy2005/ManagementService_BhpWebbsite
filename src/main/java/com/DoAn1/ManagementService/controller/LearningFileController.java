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

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateLearningFileDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateLearningFileDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResLearningFileDTO;
import com.DoAn1.ManagementService.service.LearningFileService;
import com.DoAn1.ManagementService.util.annotation.ApiMessage;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/learning-files")
public class LearningFileController {
    private static final Logger log = LoggerFactory.getLogger(LearningFileController.class);
    private final LearningFileService learningFileService;

    public LearningFileController(LearningFileService learningFileService) {
        this.learningFileService = learningFileService;
    }

    @GetMapping
    @ApiMessage("Lay danh sach learning files")
    public ResponseEntity<List<ResLearningFileDTO>> getAllLearningFiles() {
        log.info(">>> LearningFileController.getAllLearningFiles called");
        return ResponseEntity.ok(learningFileService.fetchAllLearningFiles());
    }

    @GetMapping("/{id}")
    @ApiMessage("Lay chi tiet learning file")
    public ResponseEntity<ResLearningFileDTO> getLearningFileById(@PathVariable("id") UUID id) {
        log.info(">>> LearningFileController.getLearningFileById called: id={}", id);
        return ResponseEntity.ok(learningFileService.fetchLearningFileById(id));
    }

    @PostMapping
    @ApiMessage("Tao learning file")
    public ResponseEntity<ResLearningFileDTO> createLearningFile(@Valid @RequestBody ReqCreateLearningFileDTO request) {
        log.info(">>> LearningFileController.createLearningFile called: gradeId={}, name={}", request.getGradeId(),
                request.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(learningFileService.createLearningFile(request));
    }

    @PutMapping("/{id}")
    @ApiMessage("Cap nhat learning file")
    public ResponseEntity<ResLearningFileDTO> updateLearningFile(@PathVariable("id") UUID id,
            @Valid @RequestBody ReqUpdateLearningFileDTO request) {
        log.info(">>> LearningFileController.updateLearningFile called: id={}", id);
        return ResponseEntity.ok(learningFileService.updateLearningFile(id, request));
    }

    @DeleteMapping("/{id}")
    @ApiMessage("Xoa learning file")
    public ResponseEntity<Void> deleteLearningFile(@PathVariable("id") UUID id) {
        log.info(">>> LearningFileController.deleteLearningFile called: id={}", id);
        learningFileService.deleteLearningFile(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/student/{userUuid}")
    @ApiMessage("Lay learning files hoc sinh duoc phep xem")
    public ResponseEntity<List<ResLearningFileDTO>> getAvailableLearningFilesForStudent(
            @PathVariable("userUuid") UUID userUuid) {
        log.info(">>> LearningFileController.getAvailableLearningFilesForStudent called: userUuid={}", userUuid);
        return ResponseEntity.ok(learningFileService.fetchAvailableLearningFilesForStudent(userUuid));
    }
}
