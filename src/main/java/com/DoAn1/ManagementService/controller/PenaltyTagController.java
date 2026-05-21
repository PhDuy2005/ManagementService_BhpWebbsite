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

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreatePenaltyTagDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdatePenaltyTagDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResPenaltyTagDTO;
import com.DoAn1.ManagementService.service.PenaltyTagService;
import com.DoAn1.ManagementService.util.annotation.ApiMessage;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/management/v1/penalty-tags")
public class PenaltyTagController {
    private final PenaltyTagService penaltyTagService;

    public PenaltyTagController(PenaltyTagService penaltyTagService) {
        this.penaltyTagService = penaltyTagService;
    }

    @GetMapping
    @ApiMessage("Lay danh sach penalty tags")
    public ResponseEntity<List<ResPenaltyTagDTO>> getAllPenaltyTags() {
        return ResponseEntity.ok(penaltyTagService.fetchAllPenaltyTags());
    }

    @GetMapping("/{id}")
    @ApiMessage("Lay chi tiet penalty tag")
    public ResponseEntity<ResPenaltyTagDTO> getPenaltyTagById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(penaltyTagService.fetchPenaltyTagById(id));
    }

    @PostMapping
    @ApiMessage("Tao penalty tag")
    public ResponseEntity<ResPenaltyTagDTO> createPenaltyTag(@Valid @RequestBody ReqCreatePenaltyTagDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(penaltyTagService.createPenaltyTag(request));
    }

    @PutMapping("/{id}")
    @ApiMessage("Cap nhat penalty tag")
    public ResponseEntity<ResPenaltyTagDTO> updatePenaltyTag(@PathVariable("id") Long id,
            @Valid @RequestBody ReqUpdatePenaltyTagDTO request) {
        return ResponseEntity.ok(penaltyTagService.updatePenaltyTag(id, request));
    }

    @DeleteMapping("/{id}")
    @ApiMessage("Xoa penalty tag")
    public ResponseEntity<Void> deletePenaltyTag(@PathVariable("id") Long id) {
        penaltyTagService.deletePenaltyTag(id);
        return ResponseEntity.noContent().build();
    }
}
