package com.museum.export.application.service;

import com.museum.export.domain.model.ArtworkRow;
import com.museum.export.domain.model.ExportFormat;
import com.museum.export.domain.service.ExportStrategy;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

@Component
public class DocExportStrategy implements ExportStrategy {

    private static final String[] HEADERS = {
            "ID", "Title", "Artist", "Type", "Status", "Year", "Price", "Currency", "Added"
    };

    @Override
    public ExportFormat format() {
        return ExportFormat.DOC;
    }

    @Override
    public byte[] export(List<ArtworkRow> rows) {
        try (XWPFDocument doc = new XWPFDocument();
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            XWPFParagraph title = doc.createParagraph();
            title.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun titleRun = title.createRun();
            titleRun.setBold(true);
            titleRun.setFontSize(16);
            titleRun.setText("Museum Artworks");

            XWPFTable table = doc.createTable(rows.size() + 1, HEADERS.length);
            XWPFTableRow header = table.getRow(0);
            for (int i = 0; i < HEADERS.length; i++) {
                XWPFParagraph p = header.getCell(i).getParagraphs().get(0);
                XWPFRun run = p.createRun();
                run.setBold(true);
                run.setText(HEADERS[i]);
            }

            for (int i = 0; i < rows.size(); i++) {
                ArtworkRow r = rows.get(i);
                XWPFTableRow row = table.getRow(i + 1);
                setCell(row, 0, r.id());
                setCell(row, 1, r.title());
                setCell(row, 2, r.artistName());
                setCell(row, 3, r.type());
                setCell(row, 4, r.status());
                setCell(row, 5, r.creationYear() == null ? "" : r.creationYear().toString());
                setCell(row, 6, r.price() == null ? "" : r.price().toPlainString());
                setCell(row, 7, r.currency());
                setCell(row, 8, r.addedOn() == null ? "" : r.addedOn().toString());
            }

            doc.write(baos);
            return baos.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("DOC export failed", e);
        }
    }

    private static void setCell(XWPFTableRow row, int idx, String text) {
        row.getCell(idx).setText(text == null ? "" : text);
    }
}
