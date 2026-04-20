package com.museum.artwork.application.dto;

import com.museum.artwork.domain.model.ArtworkStatus;
import com.museum.artwork.domain.model.ArtworkType;

import java.util.List;
import java.util.UUID;

public record ArtworkDto(
        UUID id,
        String title,
        Integer year,
        String description,
        UUID artistId,
        String artistName,
        ArtworkType type,
        MoneyDto price,
        ArtworkStatus status,
        String gallerySection,
        List<ArtworkImageDto> images) {
}
