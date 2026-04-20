package com.museum.artwork.presentation.request;

import com.museum.artwork.domain.model.ArtworkStatus;
import com.museum.artwork.domain.model.ArtworkType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateArtworkRequest(
        @NotBlank @Size(max = 300) String title,
        Integer year,
        String description,
        @NotNull UUID artistId,
        @NotNull ArtworkType type,
        @NotNull @DecimalMin("0.0") BigDecimal priceAmount,
        @Size(min = 3, max = 3) String priceCurrency,
        ArtworkStatus status,
        @Size(max = 100) String gallerySection) {
}
