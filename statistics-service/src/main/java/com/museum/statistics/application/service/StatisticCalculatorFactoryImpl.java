package com.museum.statistics.application.service;

import com.museum.statistics.domain.model.StatisticType;
import com.museum.statistics.domain.service.StatisticCalculator;
import com.museum.statistics.domain.service.StatisticCalculatorFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Factory Method implementation. Spring injects every StatisticCalculator,
 * we index them by type and dispatch on demand. New statistic = new @Component
 * implementing StatisticCalculator. No edits here.
 */
@Component
public class StatisticCalculatorFactoryImpl implements StatisticCalculatorFactory {

    private final Map<StatisticType, StatisticCalculator> byType;

    public StatisticCalculatorFactoryImpl(List<StatisticCalculator> calculators) {
        this.byType = calculators.stream()
                .collect(Collectors.toUnmodifiableMap(StatisticCalculator::type, Function.identity()));
    }

    @Override
    public StatisticCalculator calculatorFor(StatisticType type) {
        StatisticCalculator c = byType.get(type);
        if (c == null) {
            throw new IllegalArgumentException("No calculator registered for type: " + type);
        }
        return c;
    }

    @Override
    public Set<StatisticType> availableTypes() {
        return byType.keySet();
    }
}
