package com.museum.export.application.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.museum.export.domain.model.ArtworkRow;
import com.museum.export.domain.model.ExportFormat;
import com.museum.export.domain.service.ExportStrategy;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class JsonExportStrategy implements ExportStrategy {

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(SerializationFeature.INDENT_OUTPUT);

    @Override
    public ExportFormat format() {
        return ExportFormat.JSON;
    }

    @Override
    public byte[] export(List<ArtworkRow> rows) {
        try {
            return mapper.writeValueAsBytes(rows);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("JSON export failed", e);
        }
    }
}
