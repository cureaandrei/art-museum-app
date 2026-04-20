package com.museum.statistics.infrastructure.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SaleSummary(
        UUID id,
        UUID artworkId,
        UUID artistId,
        String artistName,
        BigDecimal salePrice,
        String currency,
        LocalDate soldOn
) {
}
