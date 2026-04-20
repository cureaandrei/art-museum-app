package com.museum.export.application.service;

import com.museum.export.domain.model.ArtworkRow;
import com.museum.export.domain.model.ExportFormat;
import com.museum.export.domain.service.ExportStrategy;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.UncheckedIOException;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class CsvExportStrategy implements ExportStrategy {

    private static final String[] HEADERS = {
            "id", "title", "artistName", "type", "status",
            "creationYear", "price", "currency", "addedOn"
    };

    @Override
    public ExportFormat format() {
        return ExportFormat.CSV;
    }

    @Override
    public byte[] export(List<ArtworkRow> rows) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (OutputStreamWriter w = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
             CSVPrinter printer = new CSVPrinter(w, CSVFormat.DEFAULT.builder().setHeader(HEADERS).build())) {
            for (ArtworkRow r : rows) {
                printer.printRecord(
                        r.id(),
                        r.title(),
                        r.artistName(),
                        r.type(),
                        r.status(),
                        r.creationYear(),
                        r.price(),
                        r.currency(),
                        r.addedOn()
                );
            }
            printer.flush();
        } catch (IOException e) {
            throw new UncheckedIOException("CSV export failed", e);
        }
        return baos.toByteArray();
    }
}
