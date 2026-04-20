package com.museum.statistics.domain.service;

import com.museum.statistics.domain.model.StatisticType;

import java.util.Set;

public interface StatisticCalculatorFactory {
    StatisticCalculator calculatorFor(StatisticType type);

    Set<StatisticType> availableTypes();
}
