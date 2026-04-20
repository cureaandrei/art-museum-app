package com.museum.artwork.application.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ArtistDetailDto(
        UUID id,
        String name,
        LocalDate birthDate,
        String birthPlace,
        String nationality,
        String biography,
        boolean hasPhoto,
        List<ArtworkDto> artworks) {
}
