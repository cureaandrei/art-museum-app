package com.museum.artwork.application.dto;

import java.time.Instant;
import java.util.UUID;

public record SaleDto(
        UUID id,
        UUID artworkId,
        String artworkTitle,
        UUID soldByUserId,
        Instant saleDate,
        MoneyDto salePrice) {
}
