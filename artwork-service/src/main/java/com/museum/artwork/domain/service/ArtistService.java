package com.museum.artwork.domain.service;

import com.museum.artwork.application.dto.ArtistDto;
import com.museum.artwork.application.dto.ArtistDetailDto;
import com.museum.artwork.application.dto.CreateArtistCommand;
import com.museum.artwork.application.dto.UpdateArtistCommand;

import java.util.List;
import java.util.UUID;

public interface ArtistService {
    ArtistDto create(CreateArtistCommand cmd);
    ArtistDto update(UUID id, UpdateArtistCommand cmd);
    void delete(UUID id);
    ArtistDetailDto getDetail(UUID id);
    List<ArtistDto> listAll();
    List<ArtistDto> searchByName(String namePart);
}
