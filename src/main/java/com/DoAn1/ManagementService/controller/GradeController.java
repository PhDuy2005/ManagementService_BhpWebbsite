package com.DoAn1.ManagementService.controller;

import java.util.List;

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

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateGradeDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateGradeDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResGradeDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResGradeListDTO;
import com.DoAn1.ManagementService.service.GradeService;
import com.DoAn1.ManagementService.util.annotation.ApiMessage;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/management/v1/grades")
public class GradeController {
    private final GradeService gradeService;

    public GradeController(GradeService gradeService) {
        this.gradeService = gradeService;
    }

    @GetMapping
    @ApiMessage("Lay danh sach grades")
    public ResponseEntity<ResGradeListDTO> getAllGrades() {
        return ResponseEntity.ok(gradeService.fetchAllGrades());
    }

    @GetMapping("/{id}")
    @ApiMessage("Lay chi tiet grade")
    public ResponseEntity<ResGradeDTO> getGradeById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(gradeService.fetchGradeById(id));
    }

    @PostMapping
    @ApiMessage("Tao grade")
    public ResponseEntity<ResGradeDTO> createGrade(@Valid @RequestBody ReqCreateGradeDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(gradeService.createGrade(request));
    }

    @PutMapping("/{id}")
    @ApiMessage("Cap nhat grade")
    public ResponseEntity<ResGradeDTO> updateGrade(@PathVariable("id") Long id,
            @Valid @RequestBody ReqUpdateGradeDTO request) {
        return ResponseEntity.ok(gradeService.updateGrade(id, request));
    }

    @DeleteMapping("/{id}")
    @ApiMessage("Xoa grade")
    public ResponseEntity<Void> deleteGrade(@PathVariable("id") Long id) {
        gradeService.deleteGrade(id);
        return ResponseEntity.noContent().build();
    }
}
