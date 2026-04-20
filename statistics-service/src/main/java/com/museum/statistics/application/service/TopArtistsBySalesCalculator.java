package com.museum.statistics.application.service;

import com.museum.statistics.domain.model.StatisticPoint;
import com.museum.statistics.domain.model.StatisticReport;
import com.museum.statistics.domain.model.StatisticType;
import com.museum.statistics.domain.service.StatisticCalculator;
import com.museum.statistics.infrastructure.client.ArtworkClient;
import com.museum.statistics.infrastructure.client.dto.SaleSummary;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class TopArtistsBySalesCalculator implements StatisticCalculator {

    private static final int TOP_N = 10;

    private final ArtworkClient artworkClient;

    public TopArtistsBySalesCalculator(ArtworkClient artworkClient) {
        this.artworkClient = artworkClient;
    }

    @Override
    public StatisticType type() {
        return StatisticType.TOP_ARTISTS_BY_SALES;
    }

    @Override
    public StatisticReport calculate() {
        Map<String, BigDecimal> totals = new HashMap<>();
        for (SaleSummary s : artworkClient.listSales()) {
            if (s.salePrice() == null) continue;
            String name = s.artistName() == null ? "Unknown" : s.artistName();
            totals.merge(name, s.salePrice(), BigDecimal::add);
        }
        List<StatisticPoint> points = totals.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .limit(TOP_N)
                .map(e -> StatisticPoint.of(e.getKey(), e.getValue()))
                .toList();
        return new StatisticReport(type(), "Top artists by total sales", points);
    }
}
