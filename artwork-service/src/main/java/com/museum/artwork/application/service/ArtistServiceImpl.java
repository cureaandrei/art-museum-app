package com.museum.artwork.application.service;

import com.museum.artwork.application.dto.ArtistDetailDto;
import com.museum.artwork.application.dto.ArtistDto;
import com.museum.artwork.application.dto.ArtworkDto;
import com.museum.artwork.application.dto.CreateArtistCommand;
import com.museum.artwork.application.dto.UpdateArtistCommand;
import com.museum.artwork.domain.model.Artist;
import com.museum.artwork.domain.model.Artwork;
import com.museum.artwork.domain.repository.ArtistRepository;
import com.museum.artwork.domain.repository.ArtworkRepository;
import com.museum.artwork.domain.service.ArtistService;
import com.museum.artwork.infrastructure.mapper.ArtistMapper;
import com.museum.artwork.infrastructure.mapper.ArtworkMapper;
import com.museum.artwork.presentation.controller.ConflictException;
import com.museum.artwork.presentation.controller.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ArtistServiceImpl implements ArtistService {

    private final ArtistRepository artists;
    private final ArtworkRepository artworks;
    private final ArtistMapper artistMapper;
    private final ArtworkMapper artworkMapper;

    public ArtistServiceImpl(ArtistRepository artists, ArtworkRepository artworks,
                             ArtistMapper artistMapper, ArtworkMapper artworkMapper) {
        this.artists = artists;
        this.artworks = artworks;
        this.artistMapper = artistMapper;
        this.artworkMapper = artworkMapper;
    }

    @Override
    @Transactional
    public ArtistDto create(CreateArtistCommand cmd) {
        Artist artist = Artist.create(cmd.name(), cmd.birthDate(), cmd.birthPlace(),
                cmd.nationality(), cmd.biography(), cmd.photo());
        return artistMapper.toDto(artists.save(artist));
    }

    @Override
    @Transactional
    public ArtistDto update(UUID id, UpdateArtistCommand cmd) {
        Artist artist = artists.findById(id)
                .orElseThrow(() -> new NotFoundException("Artist not found: " + id));
        artist.update(cmd.name(), cmd.birthDate(), cmd.birthPlace(),
                cmd.nationality(), cmd.biography(), cmd.photo());
        return artistMapper.toDto(artists.save(artist));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        if (!artists.existsById(id)) {
            throw new NotFoundException("Artist not found: " + id);
        }
        // DB has ON DELETE RESTRICT — guard with a friendlier message.
        if (!artworks.findByArtistId(id).isEmpty()) {
            throw new ConflictException("Cannot delete artist with existing artworks: " + id);
        }
        artists.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public ArtistDetailDto getDetail(UUID id) {
        Artist artist = artists.findById(id)
                .orElseThrow(() -> new NotFoundException("Artist not found: " + id));
        List<Artwork> works = artworks.findByArtistId(id);
        List<ArtworkDto> workDtos = works.stream()
                .map(w -> artworkMapper.toDto(w, artist.getName()))
                .toList();
        return new ArtistDetailDto(
                artist.getId(), artist.getName(), artist.getBirthDate(),
                artist.getBirthPlace(), artist.getNationality(), artist.getBiography(),
                artist.getPhoto() != null && artist.getPhoto().length > 0,
                workDtos);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ArtistDto> listAll() {
        return artists.findAll().stream().map(artistMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ArtistDto> searchByName(String namePart) {
        return artists.searchByName(namePart).stream().map(artistMapper::toDto).toList();
    }
}
