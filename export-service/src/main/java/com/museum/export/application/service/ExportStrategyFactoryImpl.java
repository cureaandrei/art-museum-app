package com.museum.export.application.service;

import com.museum.export.domain.model.ExportFormat;
import com.museum.export.domain.service.ExportStrategy;
import com.museum.export.domain.service.ExportStrategyFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Factory Method implementation. Spring injects every ExportStrategy bean,
 * we index them by format and hand back the right one on demand. New format
 * = new @Component implementing ExportStrategy. No edits here.
 */
@Component
public class ExportStrategyFactoryImpl implements ExportStrategyFactory {

    private final Map<ExportFormat, ExportStrategy> byFormat;

    public ExportStrategyFactoryImpl(List<ExportStrategy> strategies) {
        this.byFormat = strategies.stream()
                .collect(Collectors.toUnmodifiableMap(ExportStrategy::format, Function.identity()));
    }

    @Override
    public ExportStrategy strategyFor(ExportFormat format) {
        ExportStrategy strategy = byFormat.get(format);
        if (strategy == null) {
            throw new IllegalArgumentException("No export strategy registered for format: " + format);
        }
        return strategy;
    }
}
