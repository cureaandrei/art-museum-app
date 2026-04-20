package com.museum.artwork.infrastructure.persistence;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "sales")
public class SaleJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "uuid")
    private UUID id;

    @Column(name = "artwork_id", nullable = false, columnDefinition = "uuid")
    private UUID artworkId;

    @Column(name = "artwork_title", nullable = false, length = 300)
    private String artworkTitle;

    @Column(name = "sold_by_user_id", nullable = false, columnDefinition = "uuid")
    private UUID soldByUserId;

    @Column(name = "sale_date", nullable = false)
    private Instant saleDate;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount",   column = @Column(name = "sale_price_amount", nullable = false, precision = 12, scale = 2)),
            @AttributeOverride(name = "currency", column = @Column(name = "sale_price_currency", nullable = false, length = 3))
    })
    private MoneyEmbeddable salePrice;

    public SaleJpaEntity() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getArtworkId() { return artworkId; }
    public void setArtworkId(UUID v) { this.artworkId = v; }
    public String getArtworkTitle() { return artworkTitle; }
    public void setArtworkTitle(String v) { this.artworkTitle = v; }
    public UUID getSoldByUserId() { return soldByUserId; }
    public void setSoldByUserId(UUID v) { this.soldByUserId = v; }
    public Instant getSaleDate() { return saleDate; }
    public void setSaleDate(Instant v) { this.saleDate = v; }
    public MoneyEmbeddable getSalePrice() { return salePrice; }
    public void setSalePrice(MoneyEmbeddable v) { this.salePrice = v; }
}
