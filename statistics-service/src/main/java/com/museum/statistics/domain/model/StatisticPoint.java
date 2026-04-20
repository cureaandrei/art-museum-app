package com.museum.statistics.domain.model;

import java.math.BigDecimal;

public record StatisticPoint(String label, BigDecimal value) {
    public static StatisticPoint of(String label, long count) {
        return new StatisticPoint(label, BigDecimal.valueOf(count));
    }

    public static StatisticPoint of(String label, BigDecimal amount) {
        return new StatisticPoint(label, amount);
    }
}
