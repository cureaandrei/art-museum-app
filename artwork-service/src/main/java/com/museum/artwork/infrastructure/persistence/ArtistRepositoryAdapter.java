package com.museum.artwork.infrastructure.persistence;

import com.museum.artwork.domain.model.Artist;
import com.museum.artwork.domain.repository.ArtistRepository;
import com.museum.artwork.infrastructure.mapper.ArtistMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ArtistRepositoryAdapter implements ArtistRepository {

    private final ArtistJpaRepository jpa;
    private final ArtistMapper mapper;

    public ArtistRepositoryAdapter(ArtistJpaRepository jpa, ArtistMapper mapper) {
        this.jpa = jpa;
        this.mapper = mapper;
    }

    @Override
    public Artist save(Artist artist) {
        return mapper.toDomain(jpa.save(mapper.toJpa(artist)));
    }

    @Override
    public Optional<Artist> findById(UUID id) {
        return jpa.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Artist> findAll() {
        return jpa.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Artist> searchByName(String namePart) {
        return jpa.searchByName(namePart).stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(UUID id) {
        jpa.deleteById(id);
    }

    @Override
    public boolean existsById(UUID id) {
        return jpa.existsById(id);
    }
}
