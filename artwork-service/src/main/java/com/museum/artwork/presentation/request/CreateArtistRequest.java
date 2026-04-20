package com.museum.artwork.presentation.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateArtistRequest(
        @NotBlank @Size(max = 200) String name,
        LocalDate birthDate,
        @Size(max = 150) String birthPlace,
        @Size(max = 100) String nationality,
        String biography,
        /** Base64-encoded image bytes (optional). */
        String photoBase64) {
}
