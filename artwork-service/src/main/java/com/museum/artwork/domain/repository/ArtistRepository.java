package com.museum.artwork.domain.repository;

import com.museum.artwork.domain.model.Artist;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ArtistRepository {
    Artist save(Artist artist);
    Optional<Artist> findById(UUID id);
    List<Artist> findAll();
    List<Artist> searchByName(String namePart);
    void deleteById(UUID id);
    boolean existsById(UUID id);
}
