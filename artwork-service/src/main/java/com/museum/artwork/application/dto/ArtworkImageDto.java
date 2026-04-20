package com.museum.artwork.application.dto;

import java.util.UUID;

public record ArtworkImageDto(
        UUID id,
        String contentType,
        int displayOrder) {
    /** Only metadata — image bytes are served via a dedicated endpoint to keep payloads small. */
}
