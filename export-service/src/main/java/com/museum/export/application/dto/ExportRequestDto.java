package com.museum.export.application.dto;

import com.museum.export.domain.model.ArtworkRow;
import com.museum.export.domain.model.ExportFormat;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ExportRequestDto(
        @NotNull ExportFormat format,
        @NotEmpty List<ArtworkRow> artworks
) {
}
