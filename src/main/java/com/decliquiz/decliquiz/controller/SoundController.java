package com.decliquiz.decliquiz.controller;

import com.decliquiz.decliquiz.entity.SoundType;
import com.decliquiz.decliquiz.service.SoundService;
import org.springframework.web.bind.annotation.*;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.io.IOException;

@RestController
@RequestMapping("/api/sounds")
public class SoundController {

    private final SoundService soundService;

    public SoundController(SoundService soundService) {
        this.soundService = soundService;
    }

    @GetMapping("/{type}")
    public ResponseEntity<Resource> getSound(@PathVariable SoundType type) throws IOException {
        Resource resource = soundService.getSoundByType(type);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

 }