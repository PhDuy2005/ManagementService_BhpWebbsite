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

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreatePeriodDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdatePeriodDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResPeriodDTO;
import com.DoAn1.ManagementService.service.PeriodService;
import com.DoAn1.ManagementService.util.annotation.ApiMessage;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/management/v1/periods")
public class PeriodController {
    private final PeriodService periodService;

    public PeriodController(PeriodService periodService) {
        this.periodService = periodService;
    }

    @GetMapping
    @ApiMessage("Lay danh sach periods")
    public ResponseEntity<List<ResPeriodDTO>> getAllPeriods() {
        return ResponseEntity.ok(periodService.fetchAllPeriods());
    }

    @GetMapping("/{id}")
    @ApiMessage("Lay chi tiet period")
    public ResponseEntity<ResPeriodDTO> getPeriodById(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(periodService.fetchPeriodById(id));
    }

    @PostMapping
    @ApiMessage("Tao period")
    public ResponseEntity<ResPeriodDTO> createPeriod(@Valid @RequestBody ReqCreatePeriodDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(periodService.createPeriod(request));
    }

    @PutMapping("/{id}")
    @ApiMessage("Cap nhat period")
    public ResponseEntity<ResPeriodDTO> updatePeriod(@PathVariable("id") UUID id,
            @Valid @RequestBody ReqUpdatePeriodDTO request) {
        return ResponseEntity.ok(periodService.updatePeriod(id, request));
    }

    @DeleteMapping("/{id}")
    @ApiMessage("Xoa period")
    public ResponseEntity<Void> deletePeriod(@PathVariable("id") UUID id) {
        periodService.deletePeriod(id);
        return ResponseEntity.noContent().build();
    }
}
