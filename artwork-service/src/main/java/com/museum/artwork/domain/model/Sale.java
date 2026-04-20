package com.museum.artwork.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class Sale {

    private final UUID id;
    private final UUID artworkId;
    private final String artworkTitle;
    private final UUID soldByUserId;
    private final Instant saleDate;
    private final Money salePrice;

    public Sale(UUID id, UUID artworkId, String artworkTitle, UUID soldByUserId,
                Instant saleDate, Money salePrice) {
        this.id = Objects.requireNonNull(id, "id");
        this.artworkId = Objects.requireNonNull(artworkId, "artworkId");
        this.artworkTitle = Objects.requireNonNull(artworkTitle, "artworkTitle");
        this.soldByUserId = Objects.requireNonNull(soldByUserId, "soldByUserId");
        this.saleDate = Objects.requireNonNull(saleDate, "saleDate");
        this.salePrice = Objects.requireNonNull(salePrice, "salePrice");
    }

    public static Sale record(Artwork artwork, UUID soldByUserId, Money salePrice) {
        return new Sale(UUID.randomUUID(), artwork.getId(), artwork.getTitle(),
                soldByUserId, Instant.now(), salePrice);
    }

    public UUID getId() { return id; }
    public UUID getArtworkId() { return artworkId; }
    public String getArtworkTitle() { return artworkTitle; }
    public UUID getSoldByUserId() { return soldByUserId; }
    public Instant getSaleDate() { return saleDate; }
    public Money getSalePrice() { return salePrice; }
}
