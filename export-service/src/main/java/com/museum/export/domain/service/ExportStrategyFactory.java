package com.museum.export.domain.service;

import com.museum.export.domain.model.ExportFormat;

/** Factory Method: hands back the right strategy for the requested format. */
public interface ExportStrategyFactory {
    ExportStrategy strategyFor(ExportFormat format);
}
