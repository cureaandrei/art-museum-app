package com.museum.statistics.application.service;

import com.museum.statistics.domain.model.StatisticPoint;
import com.museum.statistics.domain.model.StatisticReport;
import com.museum.statistics.domain.model.StatisticType;
import com.museum.statistics.domain.service.StatisticCalculator;
import com.museum.statistics.infrastructure.client.ArtworkClient;
import com.museum.statistics.infrastructure.client.dto.SaleSummary;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Component
public class SalesPerMonthCalculator implements StatisticCalculator {

    private static final DateTimeFormatter LABEL = DateTimeFormatter.ofPattern("yyyy-MM");

    private final ArtworkClient artworkClient;

    public SalesPerMonthCalculator(ArtworkClient artworkClient) {
        this.artworkClient = artworkClient;
    }

    @Override
    public StatisticType type() {
        return StatisticType.SALES_PER_MONTH;
    }

    @Override
    public StatisticReport calculate() {
        Map<YearMonth, BigDecimal> totals = new TreeMap<>();
        for (SaleSummary s : artworkClient.listSales()) {
            if (s.soldOn() == null || s.salePrice() == null) continue;
            YearMonth ym = YearMonth.from(s.soldOn());
            totals.merge(ym, s.salePrice(), BigDecimal::add);
        }
        List<StatisticPoint> points = totals.entrySet().stream()
                .map(e -> StatisticPoint.of(e.getKey().format(LABEL), e.getValue()))
                .toList();
        return new StatisticReport(type(), "Sales revenue per month", points);
    }
}
