package com.museum.artwork.infrastructure.persistence;

import com.museum.artwork.domain.model.ArtworkStatus;
import com.museum.artwork.domain.model.ArtworkType;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "artworks")
public class ArtworkJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "uuid")
    private UUID id;

    @Column(name = "title", nullable = false, length = 300)
    private String title;

    @Column(name = "year")
    private Integer year;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "artist_id", nullable = false, columnDefinition = "uuid")
    private UUID artistId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 50)
    private ArtworkType type;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount",   column = @Column(name = "price_amount", nullable = false, precision = 12, scale = 2)),
            @AttributeOverride(name = "currency", column = @Column(name = "price_currency", nullable = false, length = 3))
    })
    private MoneyEmbeddable price;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private ArtworkStatus status;

    @Column(name = "gallery_section", length = 100)
    private String gallerySection;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "artworkId", cascade = CascadeType.ALL,
               fetch = FetchType.LAZY, orphanRemoval = true)
    @OrderBy("displayOrder ASC")
    private List<ArtworkImageJpaEntity> images = new ArrayList<>();

    public ArtworkJpaEntity() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String v) { this.title = v; }
    public Integer getYear() { return year; }
    public void setYear(Integer v) { this.year = v; }
    public String getDescription() { return description; }
    public void setDescription(String v) { this.description = v; }
    public UUID getArtistId() { return artistId; }
    public void setArtistId(UUID v) { this.artistId = v; }
    public ArtworkType getType() { return type; }
    public void setType(ArtworkType v) { this.type = v; }
    public MoneyEmbeddable getPrice() { return price; }
    public void setPrice(MoneyEmbeddable v) { this.price = v; }
    public ArtworkStatus getStatus() { return status; }
    public void setStatus(ArtworkStatus v) { this.status = v; }
    public String getGallerySection() { return gallerySection; }
    public void setGallerySection(String v) { this.gallerySection = v; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant v) { this.createdAt = v; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant v) { this.updatedAt = v; }
    public List<ArtworkImageJpaEntity> getImages() { return images; }
    public void setImages(List<ArtworkImageJpaEntity> v) { this.images = v; }
}
