package com.museum.artwork.presentation.controller;

import com.museum.artwork.application.dto.ArtistDetailDto;
import com.museum.artwork.application.dto.ArtistDto;
import com.museum.artwork.application.dto.CreateArtistCommand;
import com.museum.artwork.application.dto.UpdateArtistCommand;
import com.museum.artwork.domain.model.Artist;
import com.museum.artwork.domain.repository.ArtistRepository;
import com.museum.artwork.domain.service.ArtistService;
import com.museum.artwork.presentation.request.CreateArtistRequest;
import com.museum.artwork.presentation.request.UpdateArtistRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Base64;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/artists")
public class ArtistController {

    private final ArtistService artistService;
    private final ArtistRepository artists; // for /photo

    public ArtistController(ArtistService artistService, ArtistRepository artists) {
        this.artistService = artistService;
        this.artists = artists;
    }

    @GetMapping
    public List<ArtistDto> list() {
        return artistService.listAll();
    }

    @GetMapping("/search")
    public List<ArtistDto> search(@RequestParam("q") String q) {
        return artistService.searchByName(q);
    }

    @GetMapping("/{id}")
    public ArtistDetailDto getDetail(@PathVariable UUID id) {
        return artistService.getDetail(id);
    }

    @GetMapping("/{id}/photo")
    public ResponseEntity<byte[]> getPhoto(@PathVariable UUID id) {
        Artist artist = artists.findById(id)
                .orElseThrow(() -> new NotFoundException("Artist not found: " + id));
        if (artist.getPhoto() == null || artist.getPhoto().length == 0) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(artist.getPhoto());
    }

    @PostMapping
    public ResponseEntity<ArtistDto> create(@Valid @RequestBody CreateArtistRequest req) {
        byte[] photo = decodePhoto(req.photoBase64());
        CreateArtistCommand cmd = new CreateArtistCommand(
                req.name(), req.birthDate(), req.birthPlace(),
                req.nationality(), req.biography(), photo);
        return ResponseEntity.status(201).body(artistService.create(cmd));
    }

    @PutMapping("/{id}")
    public ArtistDto update(@PathVariable UUID id, @Valid @RequestBody UpdateArtistRequest req) {
        byte[] photo = decodePhoto(req.photoBase64());
        UpdateArtistCommand cmd = new UpdateArtistCommand(
                req.name(), req.birthDate(), req.birthPlace(),
                req.nationality(), req.biography(), photo);
        return artistService.update(id, cmd);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        artistService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private static byte[] decodePhoto(String b64) {
        if (b64 == null || b64.isBlank()) return null;
        try {
            return Base64.getDecoder().decode(b64);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("photoBase64 is not valid base64");
        }
    }
}
