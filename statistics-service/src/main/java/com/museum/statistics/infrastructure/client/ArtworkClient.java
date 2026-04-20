package com.museum.statistics.infrastructure.client;

import com.museum.statistics.infrastructure.client.dto.ArtworkSummary;
import com.museum.statistics.infrastructure.client.dto.SaleSummary;
import com.museum.statistics.config.ArtworkServiceProperties;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

/**
 * Fetches artwork + sale snapshots from the Artwork Service.
 * Forwards the caller's bearer token so downstream authz still applies.
 */
@Component
public class ArtworkClient {

    private final RestTemplate rest;
    private final String baseUrl;

    public ArtworkClient(RestTemplate artworkRestTemplate, ArtworkServiceProperties props) {
        this.rest = artworkRestTemplate;
        this.baseUrl = props.baseUrl();
    }

    public List<ArtworkSummary> listArtworks() {
        return exchange("/api/artworks", new ParameterizedTypeReference<>() {});
    }

    public List<SaleSummary> listSales() {
        return exchange("/api/sales", new ParameterizedTypeReference<>() {});
    }

    private <T> List<T> exchange(String path, ParameterizedTypeReference<List<T>> ref) {
        HttpHeaders headers = new HttpHeaders();
        String token = currentBearerToken();
        if (token != null) {
            headers.set(HttpHeaders.AUTHORIZATION, token);
        }
        ResponseEntity<List<T>> resp = rest.exchange(
                baseUrl + path, HttpMethod.GET, new HttpEntity<>(headers), ref);
        return resp.getBody() == null ? List.of() : resp.getBody();
    }

    private static String currentBearerToken() {
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) return null;
        return attrs.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
    }
}
