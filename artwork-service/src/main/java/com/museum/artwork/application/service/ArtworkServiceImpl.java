package com.museum.artwork.application.service;

import com.museum.artwork.application.dto.ArtworkDto;
import com.museum.artwork.application.dto.CreateArtworkCommand;
import com.museum.artwork.application.dto.UpdateArtworkCommand;
import com.museum.artwork.domain.model.Artist;
import com.museum.artwork.domain.model.Artwork;
import com.museum.artwork.domain.model.ArtworkImage;
import com.museum.artwork.domain.model.ArtworkStatus;
import com.museum.artwork.domain.model.ArtworkType;
import com.museum.artwork.domain.model.Money;
import com.museum.artwork.domain.repository.ArtistRepository;
import com.museum.artwork.domain.repository.ArtworkRepository;
import com.museum.artwork.domain.service.ArtworkService;
import com.museum.artwork.infrastructure.mapper.ArtworkMapper;
import com.museum.artwork.presentation.controller.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class ArtworkServiceImpl implements ArtworkService {

    private final ArtworkRepository artworks;
    private final ArtistRepository artists;
    private final ArtworkMapper mapper;

    public ArtworkServiceImpl(ArtworkRepository artworks, ArtistRepository artists, ArtworkMapper mapper) {
        this.artworks = artworks;
        this.artists = artists;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public ArtworkDto create(CreateArtworkCommand cmd) {
        Artist artist = artists.findById(cmd.artistId())
                .orElseThrow(() -> new NotFoundException("Artist not found: " + cmd.artistId()));
        String currency = cmd.priceCurrency() == null ? "RON" : cmd.priceCurrency();
        Money price = Money.of(cmd.priceAmount(), currency);
        Artwork artwork = Artwork.create(cmd.title(), cmd.year(), cmd.description(),
                cmd.artistId(), cmd.type(), price, cmd.status(), cmd.gallerySection());
        return mapper.toDto(artworks.save(artwork), artist.getName());
    }

    @Override
    @Transactional
    public ArtworkDto update(UUID id, UpdateArtworkCommand cmd) {
        Artwork artwork = artworks.findById(id)
                .orElseThrow(() -> new NotFoundException("Artwork not found: " + id));
        Money newPrice = null;
        if (cmd.priceAmount() != null) {
            String currency = cmd.priceCurrency() != null
                    ? cmd.priceCurrency()
                    : artwork.getPrice().currency();
            newPrice = Money.of(cmd.priceAmount(), currency);
        }
        artwork.update(cmd.title(), cmd.year(), cmd.description(), cmd.type(),
                newPrice, cmd.status(), cmd.gallerySection());
        Artwork saved = artworks.save(artwork);
        String artistName = artists.findById(saved.getArtistId())
                .map(Artist::getName).orElse("");
        return mapper.toDto(saved, artistName);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        if (artworks.findById(id).isEmpty()) {
            throw new NotFoundException("Artwork not found: " + id);
        }
        artworks.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public ArtworkDto getById(UUID id) {
        Artwork artwork = artworks.findById(id)
                .orElseThrow(() -> new NotFoundException("Artwork not found: " + id));
        String artistName = artists.findById(artwork.getArtistId())
                .map(Artist::getName).orElse("");
        return mapper.toDto(artwork, artistName);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ArtworkDto> listOrderedByArtist() {
        return enrichWithArtistNames(artworks.findAllOrderedByArtist());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ArtworkDto> searchByTitle(String titlePart) {
        return enrichWithArtistNames(artworks.searchByTitle(titlePart));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ArtworkDto> filter(UUID artistId, ArtworkType type, ArtworkStatus status) {
        return enrichWithArtistNames(artworks.filter(artistId, type, status));
    }

    @Override
    @Transactional
    public ArtworkDto addImage(UUID artworkId, byte[] data, String contentType, int displayOrder) {
        Artwork artwork = artworks.findById(artworkId)
                .orElseThrow(() -> new NotFoundException("Artwork not found: " + artworkId));
        ArtworkImage img = ArtworkImage.create(artworkId, data, contentType, displayOrder);
        artwork.addImage(img);
        Artwork saved = artworks.save(artwork);
        String artistName = artists.findById(saved.getArtistId())
                .map(Artist::getName).orElse("");
        return mapper.toDto(saved, artistName);
    }

    @Override
    @Transactional
    public void removeImage(UUID artworkId, UUID imageId) {
        Artwork artwork = artworks.findById(artworkId)
                .orElseThrow(() -> new NotFoundException("Artwork not found: " + artworkId));
        artwork.removeImage(imageId);
        artworks.save(artwork);
    }

    /** Batch artist lookup to avoid N+1 when listing artworks. */
    private List<ArtworkDto> enrichWithArtistNames(List<Artwork> works) {
        Map<UUID, String> nameById = new HashMap<>();
        return works.stream()
                .map(w -> {
                    String name = nameById.computeIfAbsent(w.getArtistId(),
                            id -> artists.findById(id).map(Artist::getName).orElse(""));
                    return mapper.toDto(w, name);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<ArtworkImage> findImage(UUID artworkId, UUID imageId) {
        return artworks.findById(artworkId)
                .flatMap(a -> a.getImages().stream()
                        .filter(i -> i.getId().equals(imageId))
                        .findFirst());
    }
}
