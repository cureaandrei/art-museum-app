package com.museum.statistics.domain.service;

import com.museum.statistics.domain.model.StatisticReport;
import com.museum.statistics.domain.model.StatisticType;

import java.util.List;

public interface StatisticsService {
    StatisticReport report(StatisticType type);

    List<StatisticReport> allReports();
}
