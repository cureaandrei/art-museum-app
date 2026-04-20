package com.museum.export.application.service;

import com.museum.export.application.dto.ExportResult;
import com.museum.export.domain.model.ArtworkRow;
import com.museum.export.domain.model.ExportFormat;
import com.museum.export.domain.service.ExportService;
import com.museum.export.domain.service.ExportStrategy;
import com.museum.export.domain.service.ExportStrategyFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExportServiceImpl implements ExportService {

    private final ExportStrategyFactory strategyFactory;

    public ExportServiceImpl(ExportStrategyFactory strategyFactory) {
        this.strategyFactory = strategyFactory;
    }

    @Override
    public ExportResult exportArtworks(List<ArtworkRow> rows, ExportFormat format) {
        ExportStrategy strategy = strategyFactory.strategyFor(format);
        byte[] bytes = strategy.export(rows);
        String filename = "artworks-" + System.currentTimeMillis() + "." + format.extension();
        return new ExportResult(bytes, format, filename);
    }
}
