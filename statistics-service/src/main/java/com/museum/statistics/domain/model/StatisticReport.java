package com.museum.statistics.domain.model;

import java.util.List;

public record StatisticReport(StatisticType type, String label, List<StatisticPoint> points) {
}
