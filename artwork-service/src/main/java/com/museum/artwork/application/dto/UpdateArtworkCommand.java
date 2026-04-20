package com.museum.artwork.application.dto;

import com.museum.artwork.domain.model.ArtworkStatus;
import com.museum.artwork.domain.model.ArtworkType;

import java.math.BigDecimal;

public record UpdateArtworkCommand(
        String title,
        Integer year,
        String description,
        ArtworkType type,
        BigDecimal priceAmount,
        String priceCurrency,
        ArtworkStatus status,
        String gallerySection) {
}
