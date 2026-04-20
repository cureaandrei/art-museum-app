package com.museum.artwork.domain.repository;

import com.museum.artwork.domain.model.Artwork;
import com.museum.artwork.domain.model.ArtworkStatus;
import com.museum.artwork.domain.model.ArtworkType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ArtworkRepository {
    Artwork save(Artwork artwork);
    Optional<Artwork> findById(UUID id);
    /** All artworks sorted by artist name, then title. */
    List<Artwork> findAllOrderedByArtist();
    List<Artwork> findByArtistId(UUID artistId);
    List<Artwork> findByType(ArtworkType type);
    List<Artwork> findByStatus(ArtworkStatus status);
    List<Artwork> searchByTitle(String titlePart);
    List<Artwork> filter(UUID artistId, ArtworkType type, ArtworkStatus status);
    void deleteById(UUID id);
}
