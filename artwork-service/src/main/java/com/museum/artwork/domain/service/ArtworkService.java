package com.museum.artwork.domain.service;

import com.museum.artwork.application.dto.ArtworkDto;
import com.museum.artwork.application.dto.CreateArtworkCommand;
import com.museum.artwork.application.dto.UpdateArtworkCommand;
import com.museum.artwork.domain.model.ArtworkStatus;
import com.museum.artwork.domain.model.ArtworkType;

import java.util.List;
import java.util.UUID;

public interface ArtworkService {
    ArtworkDto create(CreateArtworkCommand cmd);
    ArtworkDto update(UUID id, UpdateArtworkCommand cmd);
    void delete(UUID id);
    ArtworkDto getById(UUID id);
    List<ArtworkDto> listOrderedByArtist();
    List<ArtworkDto> searchByTitle(String titlePart);
    List<ArtworkDto> filter(UUID artistId, ArtworkType type, ArtworkStatus status);

    /** Image management — max 3 per artwork, displayOrder 1..3. */
    ArtworkDto addImage(UUID artworkId, byte[] data, String contentType, int displayOrder);
    void removeImage(UUID artworkId, UUID imageId);
}
