package com.museum.artwork.infrastructure.mapper;

import com.museum.artwork.application.dto.ArtworkDto;
import com.museum.artwork.application.dto.ArtworkImageDto;
import com.museum.artwork.application.dto.MoneyDto;
import com.museum.artwork.domain.model.Artwork;
import com.museum.artwork.domain.model.ArtworkImage;
import com.museum.artwork.domain.model.Money;
import com.museum.artwork.infrastructure.persistence.ArtworkImageJpaEntity;
import com.museum.artwork.infrastructure.persistence.ArtworkJpaEntity;
import com.museum.artwork.infrastructure.persistence.MoneyEmbeddable;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ArtworkMapper {

    public ArtworkJpaEntity toJpa(Artwork a) {
        ArtworkJpaEntity e = new ArtworkJpaEntity();
        e.setId(a.getId());
        e.setTitle(a.getTitle());
        e.setYear(a.getYear());
        e.setDescription(a.getDescription());
        e.setArtistId(a.getArtistId());
        e.setType(a.getType());
        e.setPrice(new MoneyEmbeddable(a.getPrice().amount(), a.getPrice().currency()));
        e.setStatus(a.getStatus());
        e.setGallerySection(a.getGallerySection());
        e.setCreatedAt(a.getCreatedAt());
        e.setUpdatedAt(a.getUpdatedAt());
        // Images are managed by their own adapter operations to avoid double-write surprises.
        return e;
    }

    public Artwork toDomain(ArtworkJpaEntity e) {
        Money price = new Money(e.getPrice().getAmount(), e.getPrice().getCurrency());
        List<ArtworkImage> images = e.getImages().stream()
                .map(this::toDomainImage)
                .toList();
        return new Artwork(
                e.getId(), e.getTitle(), e.getYear(), e.getDescription(),
                e.getArtistId(), e.getType(), price, e.getStatus(),
                e.getGallerySection(), images, e.getCreatedAt(), e.getUpdatedAt());
    }

    public ArtworkImage toDomainImage(ArtworkImageJpaEntity e) {
        return new ArtworkImage(
                e.getId(), e.getArtworkId(), e.getImageData(),
                e.getContentType(), e.getDisplayOrder());
    }

    public ArtworkImageJpaEntity toJpaImage(ArtworkImage img) {
        ArtworkImageJpaEntity e = new ArtworkImageJpaEntity();
        e.setId(img.getId());
        e.setArtworkId(img.getArtworkId());
        e.setImageData(img.getImageData());
        e.setContentType(img.getContentType());
        e.setDisplayOrder(img.getDisplayOrder());
        return e;
    }

    public ArtworkDto toDto(Artwork a, String artistName) {
        List<ArtworkImageDto> imgs = a.getImages().stream()
                .map(i -> new ArtworkImageDto(i.getId(), i.getContentType(), i.getDisplayOrder()))
                .toList();
        MoneyDto price = new MoneyDto(a.getPrice().amount(), a.getPrice().currency());
        return new ArtworkDto(
                a.getId(), a.getTitle(), a.getYear(), a.getDescription(),
                a.getArtistId(), artistName, a.getType(), price, a.getStatus(),
                a.getGallerySection(), imgs);
    }
}
