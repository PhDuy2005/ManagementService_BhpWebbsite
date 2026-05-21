package com.DoAn1.ManagementService.controller;

import java.util.List;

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

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateCostTagDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateCostTagDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResCostTagDTO;
import com.DoAn1.ManagementService.service.CostTagService;
import com.DoAn1.ManagementService.util.annotation.ApiMessage;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/cost-tags")
public class CostTagController {
    private static final Logger log = LoggerFactory.getLogger(CostTagController.class);
    private final CostTagService costTagService;

    public CostTagController(CostTagService costTagService) {
        this.costTagService = costTagService;
    }

    @GetMapping
    @ApiMessage("Lay danh sach cost tags")
    public ResponseEntity<List<ResCostTagDTO>> getAllCostTags() {
        log.info(">>> CostTagController.getAllCostTags called");
        return ResponseEntity.ok(costTagService.fetchAllCostTags());
    }

    @GetMapping("/{id}")
    @ApiMessage("Lay chi tiet cost tag")
    public ResponseEntity<ResCostTagDTO> getCostTagById(@PathVariable("id") Long id) {
        log.info(">>> CostTagController.getCostTagById called: id={}", id);
        return ResponseEntity.ok(costTagService.fetchCostTagById(id));
    }

    @PostMapping
    @ApiMessage("Tao cost tag")
    public ResponseEntity<ResCostTagDTO> createCostTag(@Valid @RequestBody ReqCreateCostTagDTO request) {
        log.info(">>> CostTagController.createCostTag called: name={}", request.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(costTagService.createCostTag(request));
    }

    @PutMapping("/{id}")
    @ApiMessage("Cap nhat cost tag")
    public ResponseEntity<ResCostTagDTO> updateCostTag(@PathVariable("id") Long id,
            @Valid @RequestBody ReqUpdateCostTagDTO request) {
        log.info(">>> CostTagController.updateCostTag called: id={}", id);
        return ResponseEntity.ok(costTagService.updateCostTag(id, request));
    }

    @DeleteMapping("/{id}")
    @ApiMessage("Xoa cost tag")
    public ResponseEntity<Void> deleteCostTag(@PathVariable("id") Long id) {
        log.info(">>> CostTagController.deleteCostTag called: id={}", id);
        costTagService.deleteCostTag(id);
        return ResponseEntity.noContent().build();
    }
}
