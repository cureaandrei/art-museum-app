package com.museum.artwork.application.dto;

import java.time.LocalDate;

public record UpdateArtistCommand(
        String name,
        LocalDate birthDate,
        String birthPlace,
        String nationality,
        String biography,
        byte[] photo) {
}
