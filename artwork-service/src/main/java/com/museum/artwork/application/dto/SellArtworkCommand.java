package com.museum.artwork.application.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record SellArtworkCommand(
        UUID artworkId,
        BigDecimal salePriceAmount,
        String salePriceCurrency) {
}
