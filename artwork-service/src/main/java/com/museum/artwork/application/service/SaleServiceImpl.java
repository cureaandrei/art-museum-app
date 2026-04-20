package com.museum.artwork.application.service;

import com.museum.artwork.application.dto.SaleDto;
import com.museum.artwork.application.dto.SellArtworkCommand;
import com.museum.artwork.domain.model.Artwork;
import com.museum.artwork.domain.model.Money;
import com.museum.artwork.domain.model.Sale;
import com.museum.artwork.domain.repository.ArtworkRepository;
import com.museum.artwork.domain.repository.SaleRepository;
import com.museum.artwork.domain.service.SaleService;
import com.museum.artwork.infrastructure.mapper.SaleMapper;
import com.museum.artwork.presentation.controller.ConflictException;
import com.museum.artwork.presentation.controller.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class SaleServiceImpl implements SaleService {

    private final SaleRepository sales;
    private final ArtworkRepository artworks;
    private final SaleMapper mapper;

    public SaleServiceImpl(SaleRepository sales, ArtworkRepository artworks, SaleMapper mapper) {
        this.sales = sales;
        this.artworks = artworks;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public SaleDto sell(SellArtworkCommand cmd, UUID soldByUserId) {
        Artwork artwork = artworks.findById(cmd.artworkId())
                .orElseThrow(() -> new NotFoundException("Artwork not found: " + cmd.artworkId()));

        // Default price falls back to the artwork's listed price if the caller doesn't override.
        String currency = cmd.salePriceCurrency() != null
                ? cmd.salePriceCurrency()
                : artwork.getPrice().currency();
        Money salePrice = Money.of(
                cmd.salePriceAmount() != null ? cmd.salePriceAmount() : artwork.getPrice().amount(),
                currency);

        if (!artwork.markAsSold()) {
            throw new ConflictException("Artwork already sold: " + artwork.getId());
        }
        artworks.save(artwork);
        Sale sale = Sale.record(artwork, soldByUserId, salePrice);
        return mapper.toDto(sales.save(sale));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SaleDto> listAll() {
        return sales.findAll().stream().map(mapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SaleDto> listBetween(Instant from, Instant to) {
        return sales.findBetween(from, to).stream().map(mapper::toDto).toList();
    }
}
