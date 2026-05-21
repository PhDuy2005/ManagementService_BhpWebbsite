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

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreatePenaltyDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdatePenaltyDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResPenaltyDTO;
import com.DoAn1.ManagementService.service.PenaltyService;
import com.DoAn1.ManagementService.util.annotation.ApiMessage;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/management/v1/penalties")
public class PenaltyController {
    private final PenaltyService penaltyService;

    public PenaltyController(PenaltyService penaltyService) {
        this.penaltyService = penaltyService;
    }

    @GetMapping
    @ApiMessage("Lay danh sach penalties")
    public ResponseEntity<List<ResPenaltyDTO>> getAllPenalties() {
        return ResponseEntity.ok(penaltyService.fetchAllPenalties());
    }

    @GetMapping("/{id}")
    @ApiMessage("Lay chi tiet penalty")
    public ResponseEntity<ResPenaltyDTO> getPenaltyById(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(penaltyService.fetchPenaltyById(id));
    }

    @PostMapping
    @ApiMessage("Tao penalty")
    public ResponseEntity<ResPenaltyDTO> createPenalty(@Valid @RequestBody ReqCreatePenaltyDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(penaltyService.createPenalty(request));
    }

    @PutMapping("/{id}")
    @ApiMessage("Cap nhat penalty")
    public ResponseEntity<ResPenaltyDTO> updatePenalty(@PathVariable("id") UUID id,
            @Valid @RequestBody ReqUpdatePenaltyDTO request) {
        return ResponseEntity.ok(penaltyService.updatePenalty(id, request));
    }

    @DeleteMapping("/{id}")
    @ApiMessage("Xoa penalty")
    public ResponseEntity<Void> deletePenalty(@PathVariable("id") UUID id) {
        penaltyService.deletePenalty(id);
        return ResponseEntity.noContent().build();
    }
}
