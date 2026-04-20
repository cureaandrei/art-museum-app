package com.museum.statistics.application.service;

import com.museum.statistics.domain.model.StatisticReport;
import com.museum.statistics.domain.model.StatisticType;
import com.museum.statistics.domain.service.StatisticCalculatorFactory;
import com.museum.statistics.domain.service.StatisticsService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    private final StatisticCalculatorFactory factory;

    public StatisticsServiceImpl(StatisticCalculatorFactory factory) {
        this.factory = factory;
    }

    @Override
    public StatisticReport report(StatisticType type) {
        return factory.calculatorFor(type).calculate();
    }

    @Override
    public List<StatisticReport> allReports() {
        return factory.availableTypes().stream()
                .map(t -> factory.calculatorFor(t).calculate())
                .toList();
    }
}
