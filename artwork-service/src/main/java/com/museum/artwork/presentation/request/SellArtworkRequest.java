package com.museum.artwork.presentation.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record SellArtworkRequest(
        @NotNull UUID artworkId,
        @DecimalMin("0.0") BigDecimal salePriceAmount,
        @Size(min = 3, max = 3) String salePriceCurrency) {
}
