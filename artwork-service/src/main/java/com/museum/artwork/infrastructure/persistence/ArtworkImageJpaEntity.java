package com.museum.artwork.infrastructure.persistence;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "artwork_images")
public class ArtworkImageJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "uuid")
    private UUID id;

    @Column(name = "artwork_id", nullable = false, columnDefinition = "uuid")
    private UUID artworkId;

    @Column(name = "image_data", nullable = false, columnDefinition = "bytea")
    private byte[] imageData;

    @Column(name = "content_type", nullable = false, length = 50)
    private String contentType;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    public ArtworkImageJpaEntity() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getArtworkId() { return artworkId; }
    public void setArtworkId(UUID v) { this.artworkId = v; }
    public byte[] getImageData() { return imageData; }
    public void setImageData(byte[] v) { this.imageData = v; }
    public String getContentType() { return contentType; }
    public void setContentType(String v) { this.contentType = v; }
    public int getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(int v) { this.displayOrder = v; }
}
