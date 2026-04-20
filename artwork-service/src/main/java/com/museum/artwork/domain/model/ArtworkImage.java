package com.museum.artwork.domain.model;

import java.util.Objects;
import java.util.UUID;

public class ArtworkImage {

    private final UUID id;
    private final UUID artworkId;
    private final byte[] imageData;
    private final String contentType;
    private final int displayOrder;

    public ArtworkImage(UUID id, UUID artworkId, byte[] imageData, String contentType, int displayOrder) {
        if (displayOrder < 1 || displayOrder > 3) {
            throw new IllegalArgumentException("displayOrder must be 1..3");
        }
        this.id = Objects.requireNonNull(id, "id");
        this.artworkId = Objects.requireNonNull(artworkId, "artworkId");
        this.imageData = Objects.requireNonNull(imageData, "imageData");
        this.contentType = Objects.requireNonNull(contentType, "contentType");
        this.displayOrder = displayOrder;
    }

    public static ArtworkImage create(UUID artworkId, byte[] imageData, String contentType, int displayOrder) {
        return new ArtworkImage(UUID.randomUUID(), artworkId, imageData, contentType, displayOrder);
    }

    public UUID getId() { return id; }
    public UUID getArtworkId() { return artworkId; }
    public byte[] getImageData() { return imageData; }
    public String getContentType() { return contentType; }
    public int getDisplayOrder() { return displayOrder; }
}
