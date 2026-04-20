package com.museum.artwork.domain.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Artwork {

    public static final int MAX_IMAGES = 3;

    private final UUID id;
    private String title;
    private Integer year;
    private String description;
    private final UUID artistId;
    private ArtworkType type;
    private Money price;
    private ArtworkStatus status;
    private String gallerySection;
    private final List<ArtworkImage> images;
    private final Instant createdAt;
    private Instant updatedAt;

    public Artwork(UUID id, String title, Integer year, String description, UUID artistId,
                   ArtworkType type, Money price, ArtworkStatus status, String gallerySection,
                   List<ArtworkImage> images, Instant createdAt, Instant updatedAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.title = Objects.requireNonNull(title, "title");
        this.year = year;
        this.description = description;
        this.artistId = Objects.requireNonNull(artistId, "artistId");
        this.type = Objects.requireNonNull(type, "type");
        this.price = Objects.requireNonNull(price, "price");
        this.status = Objects.requireNonNull(status, "status");
        this.gallerySection = gallerySection;
        this.images = images == null ? new ArrayList<>() : new ArrayList<>(images);
        if (this.images.size() > MAX_IMAGES) {
            throw new IllegalArgumentException("Artwork cannot have more than " + MAX_IMAGES + " images");
        }
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt");
    }

    public static Artwork create(String title, Integer year, String description, UUID artistId,
                                 ArtworkType type, Money price, ArtworkStatus status,
                                 String gallerySection) {
        Instant now = Instant.now();
        return new Artwork(UUID.randomUUID(), title, year, description, artistId,
                type, price, status == null ? ArtworkStatus.ON_DISPLAY : status,
                gallerySection, List.of(), now, now);
    }

    public void update(String title, Integer year, String description, ArtworkType type,
                       Money price, ArtworkStatus status, String gallerySection) {
        if (title != null) this.title = title;
        if (year != null) this.year = year;
        if (description != null) this.description = description;
        if (type != null) this.type = type;
        if (price != null) this.price = price;
        if (status != null) this.status = status;
        if (gallerySection != null) this.gallerySection = gallerySection;
        this.updatedAt = Instant.now();
    }

    /** Marks the artwork as sold. Returns false if it was already sold (idempotency guard). */
    public boolean markAsSold() {
        if (this.status == ArtworkStatus.SOLD) return false;
        this.status = ArtworkStatus.SOLD;
        this.updatedAt = Instant.now();
        return true;
    }

    public void addImage(ArtworkImage image) {
        if (this.images.size() >= MAX_IMAGES) {
            throw new IllegalStateException("Artwork already has " + MAX_IMAGES + " images");
        }
        if (!this.id.equals(image.getArtworkId())) {
            throw new IllegalArgumentException("Image artworkId does not match");
        }
        this.images.add(image);
    }

    public void removeImage(UUID imageId) {
        this.images.removeIf(i -> i.getId().equals(imageId));
    }

    public UUID getId() { return id; }
    public String getTitle() { return title; }
    public Integer getYear() { return year; }
    public String getDescription() { return description; }
    public UUID getArtistId() { return artistId; }
    public ArtworkType getType() { return type; }
    public Money getPrice() { return price; }
    public ArtworkStatus getStatus() { return status; }
    public String getGallerySection() { return gallerySection; }
    public List<ArtworkImage> getImages() { return Collections.unmodifiableList(images); }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
