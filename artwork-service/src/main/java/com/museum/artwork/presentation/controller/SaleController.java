package com.museum.artwork.presentation.controller;

import com.museum.artwork.application.dto.SaleDto;
import com.museum.artwork.application.dto.SellArtworkCommand;
import com.museum.artwork.domain.service.SaleService;
import com.museum.artwork.presentation.request.SellArtworkRequest;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/sales")
public class SaleController {

    private final SaleService saleService;

    public SaleController(SaleService saleService) {
        this.saleService = saleService;
    }

    @PostMapping("/sell")
    public ResponseEntity<SaleDto> sell(@Valid @RequestBody SellArtworkRequest req,
                                        @AuthenticationPrincipal UUID soldByUserId) {
        SellArtworkCommand cmd = new SellArtworkCommand(
                req.artworkId(), req.salePriceAmount(), req.salePriceCurrency());
        return ResponseEntity.status(201).body(saleService.sell(cmd, soldByUserId));
    }

    @GetMapping
    public List<SaleDto> list(
            @RequestParam(value = "from", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(value = "to", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
        if (from != null && to != null) {
            return saleService.listBetween(from, to);
        }
        return saleService.listAll();
    }
}
