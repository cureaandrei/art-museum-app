package com.museum.artwork.domain.service;

import com.museum.artwork.application.dto.SaleDto;
import com.museum.artwork.application.dto.SellArtworkCommand;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface SaleService {
    SaleDto sell(SellArtworkCommand cmd, UUID soldByUserId);
    List<SaleDto> listAll();
    List<SaleDto> listBetween(Instant from, Instant to);
}
