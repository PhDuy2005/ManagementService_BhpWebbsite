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

import com.DoAn1.ManagementService.domain.requestDTO.ReqCreateTagDTO;
import com.DoAn1.ManagementService.domain.requestDTO.ReqUpdateTagDTO;
import com.DoAn1.ManagementService.domain.responseDTO.ResTagDTO;
import com.DoAn1.ManagementService.service.TagService;
import com.DoAn1.ManagementService.util.annotation.ApiMessage;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/tags")
public class TagController {
    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping
    @ApiMessage("Lay danh sach tags")
    public ResponseEntity<List<ResTagDTO>> getAllTags() {
        return ResponseEntity.ok(tagService.fetchAllTags());
    }

    @GetMapping("/{id}")
    @ApiMessage("Lay chi tiet tag")
    public ResponseEntity<ResTagDTO> getTagById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(tagService.fetchTagById(id));
    }

    @PostMapping
    @ApiMessage("Tao tag")
    public ResponseEntity<ResTagDTO> createTag(@Valid @RequestBody ReqCreateTagDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tagService.createTag(request));
    }

    @PutMapping("/{id}")
    @ApiMessage("Cap nhat tag")
    public ResponseEntity<ResTagDTO> updateTag(@PathVariable("id") Long id,
            @Valid @RequestBody ReqUpdateTagDTO request) {
        return ResponseEntity.ok(tagService.updateTag(id, request));
    }

    @DeleteMapping("/{id}")
    @ApiMessage("Xoa tag")
    public ResponseEntity<Void> deleteTag(@PathVariable("id") Long id) {
        tagService.deleteTag(id);
        return ResponseEntity.noContent().build();
    }
}
