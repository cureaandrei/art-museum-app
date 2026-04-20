package com.museum.artwork.presentation.controller;

import com.museum.artwork.application.dto.ArtworkDto;
import com.museum.artwork.application.dto.CreateArtworkCommand;
import com.museum.artwork.application.dto.UpdateArtworkCommand;
import com.museum.artwork.application.service.ArtworkServiceImpl;
import com.museum.artwork.domain.model.ArtworkImage;
import com.museum.artwork.domain.model.ArtworkStatus;
import com.museum.artwork.domain.model.ArtworkType;
import com.museum.artwork.domain.service.ArtworkService;
import com.museum.artwork.presentation.request.CreateArtworkRequest;
import com.museum.artwork.presentation.request.UpdateArtworkRequest;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/artworks")
public class ArtworkController {

    private final ArtworkService artworkService;
    /** Concrete impl needed for image lookup helper not in the interface. */
    private final ArtworkServiceImpl artworkServiceImpl;

    public ArtworkController(ArtworkService artworkService, ArtworkServiceImpl artworkServiceImpl) {
        this.artworkService = artworkService;
        this.artworkServiceImpl = artworkServiceImpl;
    }

    @GetMapping
    public List<ArtworkDto> list() {
        return artworkService.listOrderedByArtist();
    }

    @GetMapping("/search")
    public List<ArtworkDto> search(@RequestParam("q") String q) {
        return artworkService.searchByTitle(q);
    }

    @GetMapping("/filter")
    public List<ArtworkDto> filter(@RequestParam(required = false) UUID artistId,
                                   @RequestParam(required = false) ArtworkType type,
                                   @RequestParam(required = false) ArtworkStatus status) {
        return artworkService.filter(artistId, type, status);
    }

    @GetMapping("/{id}")
    public ArtworkDto getById(@PathVariable UUID id) {
        return artworkService.getById(id);
    }

    @GetMapping("/{artworkId}/images/{imageId}/data")
    public ResponseEntity<byte[]> getImageBytes(@PathVariable UUID artworkId,
                                                @PathVariable UUID imageId) {
        ArtworkImage img = artworkServiceImpl.findImage(artworkId, imageId)
                .orElseThrow(() -> new NotFoundException("Image not found: " + imageId));
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(img.getContentType()))
                .body(img.getImageData());
    }

    @PostMapping
    public ResponseEntity<ArtworkDto> create(@Valid @RequestBody CreateArtworkRequest req) {
        CreateArtworkCommand cmd = new CreateArtworkCommand(
                req.title(), req.year(), req.description(), req.artistId(),
                req.type(), req.priceAmount(), req.priceCurrency(),
                req.status(), req.gallerySection());
        return ResponseEntity.status(201).body(artworkService.create(cmd));
    }

    @PutMapping("/{id}")
    public ArtworkDto update(@PathVariable UUID id, @Valid @RequestBody UpdateArtworkRequest req) {
        UpdateArtworkCommand cmd = new UpdateArtworkCommand(
                req.title(), req.year(), req.description(), req.type(),
                req.priceAmount(), req.priceCurrency(),
                req.status(), req.gallerySection());
        return artworkService.update(id, cmd);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        artworkService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /** Upload an image (max 3 per artwork, displayOrder 1..3). */
    @PostMapping(value = "/{id}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ArtworkDto uploadImage(@PathVariable UUID id,
                                  @RequestParam("file") MultipartFile file,
                                  @RequestParam("displayOrder") int displayOrder) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("file is empty");
        }
        String contentType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";
        return artworkService.addImage(id, file.getBytes(), contentType, displayOrder);
    }

    @DeleteMapping("/{artworkId}/images/{imageId}")
    public ResponseEntity<Void> deleteImage(@PathVariable UUID artworkId,
                                            @PathVariable UUID imageId) {
        artworkService.removeImage(artworkId, imageId);
        return ResponseEntity.noContent().build();
    }
}
