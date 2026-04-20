package com.museum.export.presentation.controller;

import com.museum.export.application.dto.ExportRequestDto;
import com.museum.export.application.dto.ExportResult;
import com.museum.export.domain.service.ExportService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/export")
public class ExportController {

    private final ExportService exportService;

    public ExportController(ExportService exportService) {
        this.exportService = exportService;
    }

    @PostMapping("/artworks")
    public ResponseEntity<byte[]> exportArtworks(@Valid @RequestBody ExportRequestDto request) {
        ExportResult result = exportService.exportArtworks(request.artworks(), request.format());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + result.filename() + "\"")
                .contentType(MediaType.parseMediaType(result.format().contentType()))
                .body(result.content());
    }
}
