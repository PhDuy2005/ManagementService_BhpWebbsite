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

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateCostDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateCostDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResCostDTO;
import com.DoAn1.ManagementService.service.CostService;
import com.DoAn1.ManagementService.util.annotation.ApiMessage;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/costs")
public class CostController {
    private static final Logger log = LoggerFactory.getLogger(CostController.class);
    private final CostService costService;

    public CostController(CostService costService) {
        this.costService = costService;
    }

    @GetMapping
    @ApiMessage("Lay danh sach costs")
    public ResponseEntity<List<ResCostDTO>> getAllCosts() {
        log.info(">>> CostController.getAllCosts called");
        return ResponseEntity.ok(costService.fetchAllCosts());
    }

    @GetMapping("/{id}")
    @ApiMessage("Lay chi tiet cost")
    public ResponseEntity<ResCostDTO> getCostById(@PathVariable("id") UUID id) {
        log.info(">>> CostController.getCostById called: id={}", id);
        return ResponseEntity.ok(costService.fetchCostById(id));
    }

    @PostMapping
    @ApiMessage("Tao cost")
    public ResponseEntity<ResCostDTO> createCost(@Valid @RequestBody ReqCreateCostDTO request) {
        log.info(">>> CostController.createCost called: name={}, paidByUserUuid={}, costTagId={}", request.getName(),
                request.getPaidByUserUuid(), request.getCostTagId());
        return ResponseEntity.status(HttpStatus.CREATED).body(costService.createCost(request));
    }

    @PutMapping("/{id}")
    @ApiMessage("Cap nhat cost")
    public ResponseEntity<ResCostDTO> updateCost(@PathVariable("id") UUID id,
            @Valid @RequestBody ReqUpdateCostDTO request) {
        log.info(">>> CostController.updateCost called: id={}", id);
        return ResponseEntity.ok(costService.updateCost(id, request));
    }

    @DeleteMapping("/{id}")
    @ApiMessage("Xoa cost")
    public ResponseEntity<Void> deleteCost(@PathVariable("id") UUID id) {
        log.info(">>> CostController.deleteCost called: id={}", id);
        costService.deleteCost(id);
        return ResponseEntity.noContent().build();
    }
}
