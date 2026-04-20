package com.museum.statistics.infrastructure.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/** Subset of artwork fields the stats service consumes from the artwork service. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ArtworkSummary(
        UUID id,
        String title,
        UUID artistId,
        String artistName,
        String type,
        String status,
        BigDecimal price,
        String currency,
        LocalDate addedOn,
        Integer creationYear
) {
}
