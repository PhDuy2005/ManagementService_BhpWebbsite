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

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateOnlineLectureDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateOnlineLectureDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResOnlineLectureDTO;
import com.DoAn1.ManagementService.service.OnlineLectureService;
import com.DoAn1.ManagementService.util.annotation.ApiMessage;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/management/v1/online-lectures")
public class OnlineLectureController {
    private final OnlineLectureService onlineLectureService;

    public OnlineLectureController(OnlineLectureService onlineLectureService) {
        this.onlineLectureService = onlineLectureService;
    }

    @GetMapping
    @ApiMessage("Lay danh sach online lectures")
    public ResponseEntity<List<ResOnlineLectureDTO>> getAllOnlineLectures() {
        return ResponseEntity.ok(onlineLectureService.fetchAllOnlineLectures());
    }

    @GetMapping("/{id}")
    @ApiMessage("Lay chi tiet online lecture")
    public ResponseEntity<ResOnlineLectureDTO> getOnlineLectureById(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(onlineLectureService.fetchOnlineLectureById(id));
    }

    @PostMapping
    @ApiMessage("Tao online lecture")
    public ResponseEntity<ResOnlineLectureDTO> createOnlineLecture(@Valid @RequestBody ReqCreateOnlineLectureDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(onlineLectureService.createOnlineLecture(request));
    }

    @PutMapping("/{id}")
    @ApiMessage("Cap nhat online lecture")
    public ResponseEntity<ResOnlineLectureDTO> updateOnlineLecture(@PathVariable("id") UUID id,
            @Valid @RequestBody ReqUpdateOnlineLectureDTO request) {
        return ResponseEntity.ok(onlineLectureService.updateOnlineLecture(id, request));
    }

    @DeleteMapping("/{id}")
    @ApiMessage("Xoa online lecture")
    public ResponseEntity<Void> deleteOnlineLecture(@PathVariable("id") UUID id) {
        onlineLectureService.deleteOnlineLecture(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/student/{userUuid}")
    @ApiMessage("Lay online lectures hoc sinh duoc phep xem")
    public ResponseEntity<List<ResOnlineLectureDTO>> getAvailableOnlineLecturesForStudent(
            @PathVariable("userUuid") UUID userUuid) {
        return ResponseEntity.ok(onlineLectureService.fetchAvailableOnlineLecturesForStudent(userUuid));
    }
}
