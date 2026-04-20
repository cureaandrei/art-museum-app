package com.museum.export.domain.service;

import com.museum.export.domain.model.ArtworkRow;
import com.museum.export.domain.model.ExportFormat;

import java.util.List;

/**
 * Strategy pattern: each format has its own serializer.
 * Adding a new format = adding a new @Component implementing this interface — no edits elsewhere.
 */
public interface ExportStrategy {
    ExportFormat format();

    byte[] export(List<ArtworkRow> rows);
}
