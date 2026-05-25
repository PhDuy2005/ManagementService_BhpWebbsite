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

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateEmployeeRATemplateDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateEmployeeRATemplateDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResEmployeeRATemplateDTO;
import com.DoAn1.ManagementService.service.EmployeeRATemplateService;
import com.DoAn1.ManagementService.util.annotation.ApiMessage;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/employee-ra-templates")
public class EmployeeRATemplateController {
    private static final Logger log = LoggerFactory.getLogger(EmployeeRATemplateController.class);
    private final EmployeeRATemplateService employeeRATemplateService;

    public EmployeeRATemplateController(EmployeeRATemplateService employeeRATemplateService) {
        this.employeeRATemplateService = employeeRATemplateService;
    }

    @GetMapping
    @ApiMessage("Lay danh sach employee RA templates")
    public ResponseEntity<List<ResEmployeeRATemplateDTO>> getAllEmployeeRATemplates() {
        log.info(">>> EmployeeRATemplateController.getAllEmployeeRATemplates called");
        return ResponseEntity.ok(employeeRATemplateService.fetchAllEmployeeRATemplates());
    }

    @GetMapping("/{id}")
    @ApiMessage("Lay chi tiet employee RA template")
    public ResponseEntity<ResEmployeeRATemplateDTO> getEmployeeRATemplateById(@PathVariable("id") UUID id) {
        log.info(">>> EmployeeRATemplateController.getEmployeeRATemplateById called: id={}", id);
        return ResponseEntity.ok(employeeRATemplateService.fetchEmployeeRATemplateById(id));
    }

    @GetMapping("/timetable-template/{timetableTemplateId}")
    @ApiMessage("Lay employee RA template theo timetable template")
    public ResponseEntity<ResEmployeeRATemplateDTO> getEmployeeRATemplateByTimetableTemplateId(
            @PathVariable("timetableTemplateId") UUID timetableTemplateId) {
        log.info(">>> EmployeeRATemplateController.getEmployeeRATemplateByTimetableTemplateId called: timetableTemplateId={}",
                timetableTemplateId);
        return ResponseEntity.ok(employeeRATemplateService.fetchEmployeeRATemplateByTimetableTemplateId(timetableTemplateId));
    }

    @PostMapping
    @ApiMessage("Tao employee RA template")
    public ResponseEntity<ResEmployeeRATemplateDTO> createEmployeeRATemplate(
            @Valid @RequestBody ReqCreateEmployeeRATemplateDTO request) {
        log.info(">>> EmployeeRATemplateController.createEmployeeRATemplate called: timetableTemplateId={}, name={}",
                request.getTimetableTemplateId(), request.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(employeeRATemplateService.createEmployeeRATemplate(request));
    }

    @PutMapping("/{id}")
    @ApiMessage("Cap nhat employee RA template")
    public ResponseEntity<ResEmployeeRATemplateDTO> updateEmployeeRATemplate(@PathVariable("id") UUID id,
            @Valid @RequestBody ReqUpdateEmployeeRATemplateDTO request) {
        log.info(">>> EmployeeRATemplateController.updateEmployeeRATemplate called: id={}", id);
        return ResponseEntity.ok(employeeRATemplateService.updateEmployeeRATemplate(id, request));
    }

    @DeleteMapping("/{id}")
    @ApiMessage("Xoa employee RA template")
    public ResponseEntity<Void> deleteEmployeeRATemplate(@PathVariable("id") UUID id) {
        log.info(">>> EmployeeRATemplateController.deleteEmployeeRATemplate called: id={}", id);
        employeeRATemplateService.deleteEmployeeRATemplate(id);
        return ResponseEntity.noContent().build();
    }
}
