package com.museum.statistics.domain.service;

import com.museum.statistics.domain.model.StatisticReport;
import com.museum.statistics.domain.model.StatisticType;

/**
 * Strategy pattern: each statistic has its own calculator.
 * Adding a new statistic = adding a new @Component implementing this interface.
 */
public interface StatisticCalculator {
    StatisticType type();

    StatisticReport calculate();
}
