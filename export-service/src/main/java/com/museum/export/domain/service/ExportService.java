package com.museum.export.domain.service;

import com.museum.export.application.dto.ExportResult;
import com.museum.export.domain.model.ArtworkRow;
import com.museum.export.domain.model.ExportFormat;

import java.util.List;

public interface ExportService {
    ExportResult exportArtworks(List<ArtworkRow> rows, ExportFormat format);
}
