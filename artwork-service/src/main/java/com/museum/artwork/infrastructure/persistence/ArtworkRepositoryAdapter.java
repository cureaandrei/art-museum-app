package com.museum.artwork.infrastructure.persistence;

import com.museum.artwork.domain.model.Artwork;
import com.museum.artwork.domain.model.ArtworkImage;
import com.museum.artwork.domain.model.ArtworkStatus;
import com.museum.artwork.domain.model.ArtworkType;
import com.museum.artwork.domain.repository.ArtworkRepository;
import com.museum.artwork.infrastructure.mapper.ArtworkMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ArtworkRepositoryAdapter implements ArtworkRepository {

    private final ArtworkJpaRepository jpa;
    private final ArtworkMapper mapper;

    public ArtworkRepositoryAdapter(ArtworkJpaRepository jpa, ArtworkMapper mapper) {
        this.jpa = jpa;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public Artwork save(Artwork artwork) {
        // Sync image collection — the JPA OneToMany with orphanRemoval handles removals.
        ArtworkJpaEntity entity = jpa.findById(artwork.getId())
                .map(existing -> updateExisting(existing, artwork))
                .orElseGet(() -> mapper.toJpa(artwork));
        // Always rebuild images from domain state to keep adapter behavior simple.
        entity.getImages().clear();
        for (ArtworkImage img : artwork.getImages()) {
            entity.getImages().add(mapper.toJpaImage(img));
        }
        return mapper.toDomain(jpa.save(entity));
    }

    private ArtworkJpaEntity updateExisting(ArtworkJpaEntity existing, Artwork a) {
        existing.setTitle(a.getTitle());
        existing.setYear(a.getYear());
        existing.setDescription(a.getDescription());
        existing.setType(a.getType());
        existing.getPrice().setAmount(a.getPrice().amount());
        existing.getPrice().setCurrency(a.getPrice().currency());
        existing.setStatus(a.getStatus());
        existing.setGallerySection(a.getGallerySection());
        existing.setUpdatedAt(a.getUpdatedAt());
        return existing;
    }

    @Override
    public Optional<Artwork> findById(UUID id) {
        return jpa.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Artwork> findAllOrderedByArtist() {
        return jpa.findAllOrderedByArtist().stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Artwork> findByArtistId(UUID artistId) {
        return jpa.findByArtistId(artistId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Artwork> findByType(ArtworkType type) {
        return jpa.findByType(type).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Artwork> findByStatus(ArtworkStatus status) {
        return jpa.findByStatus(status).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Artwork> searchByTitle(String titlePart) {
        return jpa.searchByTitle(titlePart).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Artwork> filter(UUID artistId, ArtworkType type, ArtworkStatus status) {
        return jpa.filter(artistId, type, status).stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(UUID id) {
        jpa.deleteById(id);
    }
}
