package com.DoAn1.ManagementService.controller;

import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateUserDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateUserDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResUserDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResultPaginationDTO;
import com.DoAn1.ManagementService.service.UserService;
import com.DoAn1.ManagementService.util.annotation.ApiMessage;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @ApiMessage("Lay danh sach users")
    public ResponseEntity<ResultPaginationDTO> getAllUsers(Pageable pageable) {
        log.info(">>> UserController.getAllUsers called: page={}, size={}",
                pageable.getPageNumber() + 1, pageable.getPageSize());
        return ResponseEntity.ok(userService.handleGetAllUsers(null, pageable));
    }

    @GetMapping("/non-students")
    @ApiMessage("Lay danh sach user khong phai student")
    public ResponseEntity<List<ResUserDTO>> getAllNonStudentUsers() {
        log.info(">>> UserController.getAllNonStudentUsers called");
        return ResponseEntity.ok(userService.fetchAllNonStudentUsers());
    }

    @GetMapping("/{id}")
    @ApiMessage("Lay chi tiet user")
    public ResponseEntity<ResUserDTO> getUserById(@PathVariable("id") UUID id) {
        log.info(">>> UserController.getUserById called: userId={}", id);
        return ResponseEntity.ok(userService.handleFetchUserById(id));
    }

    @PostMapping
    @ApiMessage("Tao user")
    public ResponseEntity<ResUserDTO> createUser(@Valid @RequestBody ReqCreateUserDTO request) {
        log.info(">>> UserController.createUser called: email={}, roleId={}", request.getEmail(), request.getRoleId());
        return ResponseEntity.status(201).body(userService.createUser(request));
    }

    @PutMapping("/{id}")
    @ApiMessage("Cap nhat user")
    public ResponseEntity<ResUserDTO> updateUser(@PathVariable("id") UUID id,
            @Valid @RequestBody ReqUpdateUserDTO request) {
        log.info(">>> UserController.updateUser called: userId={}", id);
        request.setId(id);
        return ResponseEntity.ok(userService.updateUser(request));
    }

    @DeleteMapping("/{id}")
    @ApiMessage("Xoa user")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") UUID id) {
        log.info(">>> UserController.deleteUser called: userId={}", id);
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
