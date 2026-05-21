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

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreatePeriodDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdatePeriodDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResPeriodDTO;
import com.DoAn1.ManagementService.service.PeriodService;
import com.DoAn1.ManagementService.util.annotation.ApiMessage;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/periods")
public class PeriodController {
    private static final Logger log = LoggerFactory.getLogger(PeriodController.class);
    private final PeriodService periodService;

    public PeriodController(PeriodService periodService) {
        this.periodService = periodService;
    }

    @GetMapping
    @ApiMessage("Lay danh sach periods")
    public ResponseEntity<List<ResPeriodDTO>> getAllPeriods() {
        log.info(">>> PeriodController.getAllPeriods called");
        return ResponseEntity.ok(periodService.fetchAllPeriods());
    }

    @GetMapping("/{id}")
    @ApiMessage("Lay chi tiet period")
    public ResponseEntity<ResPeriodDTO> getPeriodById(@PathVariable("id") UUID id) {
        log.info(">>> PeriodController.getPeriodById called: id={}", id);
        return ResponseEntity.ok(periodService.fetchPeriodById(id));
    }

    @PostMapping
    @ApiMessage("Tao period")
    public ResponseEntity<ResPeriodDTO> createPeriod(@Valid @RequestBody ReqCreatePeriodDTO request) {
        log.info(">>> PeriodController.createPeriod called: userUuid={}, periodSettingId={}, gradeId={}, schoolYear={}",
                request.getUserUuid(), request.getPeriodSettingId(), request.getGradeId(), request.getSchoolYear());
        return ResponseEntity.status(HttpStatus.CREATED).body(periodService.createPeriod(request));
    }

    @PutMapping("/{id}")
    @ApiMessage("Cap nhat period")
    public ResponseEntity<ResPeriodDTO> updatePeriod(@PathVariable("id") UUID id,
            @Valid @RequestBody ReqUpdatePeriodDTO request) {
        log.info(">>> PeriodController.updatePeriod called: id={}", id);
        return ResponseEntity.ok(periodService.updatePeriod(id, request));
    }

    @DeleteMapping("/{id}")
    @ApiMessage("Xoa period")
    public ResponseEntity<Void> deletePeriod(@PathVariable("id") UUID id) {
        log.info(">>> PeriodController.deletePeriod called: id={}", id);
        periodService.deletePeriod(id);
        return ResponseEntity.noContent().build();
    }
}
