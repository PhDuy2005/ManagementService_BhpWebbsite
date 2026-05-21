package com.DoAn1.ManagementService.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.DoAn1.ManagementService.domain.responseDTO.ResThamSoDTO;
import com.DoAn1.ManagementService.service.ThamSoService;
import com.DoAn1.ManagementService.util.annotation.ApiMessage;

@RestController
@RequestMapping("/api/v1/tham-sos")
public class ThamSoController {
    private final ThamSoService thamSoService;

    public ThamSoController(ThamSoService thamSoService) {
        this.thamSoService = thamSoService;
    }

    @GetMapping
    @ApiMessage("Lay danh sach tham so")
    public ResponseEntity<List<ResThamSoDTO>> getAllThamSo() {
        return ResponseEntity.ok(thamSoService.fetchAllThamSo());
    }

    @GetMapping(value = "/by-school-year", params = { "schoolYear" })
    @ApiMessage("Lay danh sach tham so theo nam hoc")
    public ResponseEntity<List<ResThamSoDTO>> getAllThamSoBySchoolYear(
            @RequestParam("schoolYear") Integer schoolYear) {
        return ResponseEntity.ok(thamSoService.fetchAllThamSoBySchoolYear(schoolYear));
    }
}
