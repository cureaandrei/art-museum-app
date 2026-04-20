package com.museum.export.application.service;

import com.museum.export.domain.model.ArtworkRow;
import com.museum.export.domain.model.ExportFormat;
import com.museum.export.domain.service.ExportStrategy;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class XmlExportStrategy implements ExportStrategy {

    private final JAXBContext context;

    public XmlExportStrategy() {
        try {
            this.context = JAXBContext.newInstance(ArtworksXml.class);
        } catch (JAXBException e) {
            throw new IllegalStateException("Failed to init JAXB context", e);
        }
    }

    @Override
    public ExportFormat format() {
        return ExportFormat.XML;
    }

    @Override
    public byte[] export(List<ArtworkRow> rows) {
        try {
            ArtworksXml wrapper = new ArtworksXml();
            for (ArtworkRow r : rows) {
                wrapper.artworks.add(ArtworkXml.from(r));
            }
            Marshaller m = context.createMarshaller();
            m.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
            m.setProperty(Marshaller.JAXB_ENCODING, "UTF-8");
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            m.marshal(wrapper, baos);
            return baos.toByteArray();
        } catch (JAXBException e) {
            throw new IllegalStateException("XML export failed", e);
        }
    }

    @XmlRootElement(name = "artworks")
    @XmlAccessorType(XmlAccessType.FIELD)
    static class ArtworksXml {
        @XmlElement(name = "artwork")
        List<ArtworkXml> artworks = new ArrayList<>();
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    static class ArtworkXml {
        String id;
        String title;
        String artistName;
        String type;
        String status;
        Integer creationYear;
        BigDecimal price;
        String currency;
        LocalDate addedOn;

        static ArtworkXml from(ArtworkRow r) {
            ArtworkXml x = new ArtworkXml();
            x.id = r.id();
            x.title = r.title();
            x.artistName = r.artistName();
            x.type = r.type();
            x.status = r.status();
            x.creationYear = r.creationYear();
            x.price = r.price();
            x.currency = r.currency();
            x.addedOn = r.addedOn();
            return x;
        }
    }
}
