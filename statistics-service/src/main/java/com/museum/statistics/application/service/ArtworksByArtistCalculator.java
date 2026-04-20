package com.museum.statistics.application.service;

import com.museum.statistics.domain.model.StatisticPoint;
import com.museum.statistics.domain.model.StatisticReport;
import com.museum.statistics.domain.model.StatisticType;
import com.museum.statistics.domain.service.StatisticCalculator;
import com.museum.statistics.infrastructure.client.ArtworkClient;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class ArtworksByArtistCalculator implements StatisticCalculator {

    private final ArtworkClient artworkClient;

    public ArtworksByArtistCalculator(ArtworkClient artworkClient) {
        this.artworkClient = artworkClient;
    }

    @Override
    public StatisticType type() {
        return StatisticType.ARTWORKS_BY_ARTIST;
    }

    @Override
    public StatisticReport calculate() {
        Map<String, Long> grouped = artworkClient.listArtworks().stream()
                .map(a -> a.artistName() == null ? "Unknown" : a.artistName())
                .collect(Collectors.groupingBy(name -> name, Collectors.counting()));

        List<StatisticPoint> points = grouped.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(e -> StatisticPoint.of(e.getKey(), e.getValue()))
                .toList();

        return new StatisticReport(type(), "Artworks per artist", points);
    }
}
