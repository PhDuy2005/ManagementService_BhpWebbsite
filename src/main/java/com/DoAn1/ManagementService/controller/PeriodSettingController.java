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

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreatePeriodSettingDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdatePeriodSettingDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResPeriodSettingDTO;
import com.DoAn1.ManagementService.service.PeriodSettingService;
import com.DoAn1.ManagementService.util.annotation.ApiMessage;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/management/v1/period-settings")
public class PeriodSettingController {
    private final PeriodSettingService periodSettingService;

    public PeriodSettingController(PeriodSettingService periodSettingService) {
        this.periodSettingService = periodSettingService;
    }

    @GetMapping
    @ApiMessage("Lay danh sach period settings")
    public ResponseEntity<List<ResPeriodSettingDTO>> getAllPeriodSettings() {
        return ResponseEntity.ok(periodSettingService.fetchAllPeriodSettings());
    }

    @GetMapping("/{id}")
    @ApiMessage("Lay chi tiet period setting")
    public ResponseEntity<ResPeriodSettingDTO> getPeriodSettingById(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(periodSettingService.fetchPeriodSettingById(id));
    }

    @PostMapping
    @ApiMessage("Tao period setting")
    public ResponseEntity<ResPeriodSettingDTO> createPeriodSetting(
            @Valid @RequestBody ReqCreatePeriodSettingDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(periodSettingService.createPeriodSetting(request));
    }

    @PutMapping("/{id}")
    @ApiMessage("Cap nhat period setting")
    public ResponseEntity<ResPeriodSettingDTO> updatePeriodSetting(@PathVariable("id") UUID id,
            @Valid @RequestBody ReqUpdatePeriodSettingDTO request) {
        return ResponseEntity.ok(periodSettingService.updatePeriodSetting(id, request));
    }

    @DeleteMapping("/{id}")
    @ApiMessage("Xoa period setting")
    public ResponseEntity<Void> deletePeriodSetting(@PathVariable("id") UUID id) {
        periodSettingService.deletePeriodSetting(id);
        return ResponseEntity.noContent().build();
    }
}
