package com.maybank.favorites.service;

import com.maybank.favorites.dto.OpenStreetMapPlaceResult;
import com.maybank.favorites.dto.NominatimResult;
import java.net.URI;
import java.util.Arrays;
import java.util.List;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

// Service for interacting with the OpenStreetMap Nominatim API. Contains methods for searching places using the Nominatim API and mapping the results
@Service
public class OpenStreetMapService {

    private static final String NOMINATIM_URL = "https://nominatim.openstreetmap.org/search";

    private final RestTemplate restTemplate;

    public OpenStreetMapService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    // Search for places using the OpenStreetMap Nominatim API. Takes a text query and returns a list of matching places
    // Only used by postman for testing, not called by the frontend (which uses the OpenStreetMap JavaScript API directly)
    public List<OpenStreetMapPlaceResult> search(String query) {
        URI uri = UriComponentsBuilder.fromUriString(NOMINATIM_URL)
                .queryParam("q", query)
                .queryParam("format", "json")
                .queryParam("limit", 5)
                .build()
                .encode()
                .toUri();

        HttpHeaders headers = new HttpHeaders();
        // Nominatim rejects requests without an identifying User-Agent
        headers.set(HttpHeaders.USER_AGENT, "favorites-service/1.0");

        ResponseEntity<NominatimResult[]> response = restTemplate.exchange(
                uri, HttpMethod.GET, new HttpEntity<>(headers), NominatimResult[].class);

        NominatimResult[] body = response.getBody();
        if (body == null) {
            return List.of();
        }
        return Arrays.stream(body)
                .map(OpenStreetMapPlaceResult::from)
                .toList();
    }
}
