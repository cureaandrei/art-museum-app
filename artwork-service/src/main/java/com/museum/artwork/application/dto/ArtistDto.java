package com.museum.artwork.application.dto;

import java.time.LocalDate;
import java.util.UUID;

public record ArtistDto(
        UUID id,
        String name,
        LocalDate birthDate,
        String birthPlace,
        String nationality,
        String biography,
        boolean hasPhoto) {
}
