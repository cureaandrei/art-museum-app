package com.museum.export.domain.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Flat representation of an artwork row for export. Caller (gateway / frontend)
 * is responsible for fetching artworks and posting them here in this shape.
 * Keeping it flat keeps every strategy (CSV/JSON/XML/DOC) trivially uniform.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ArtworkRow(
        String id,
        String title,
        String artistName,
        String type,
        String status,
        Integer creationYear,
        BigDecimal price,
        String currency,
        LocalDate addedOn
) {
}
