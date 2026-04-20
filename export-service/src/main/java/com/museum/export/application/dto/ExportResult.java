package com.museum.export.application.dto;

import com.museum.export.domain.model.ExportFormat;

public record ExportResult(byte[] content, ExportFormat format, String filename) {
}
