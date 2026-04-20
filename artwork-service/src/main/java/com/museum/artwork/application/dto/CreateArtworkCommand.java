package com.museum.artwork.application.dto;

import com.museum.artwork.domain.model.ArtworkStatus;
import com.museum.artwork.domain.model.ArtworkType;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateArtworkCommand(
        String title,
        Integer year,
        String description,
        UUID artistId,
        ArtworkType type,
        BigDecimal priceAmount,
        String priceCurrency,
        ArtworkStatus status,
        String gallerySection) {
}
