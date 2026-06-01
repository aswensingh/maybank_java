package com.maybank.favorites.service;

import com.maybank.favorites.dto.GooglePlacesResponse;
import com.maybank.favorites.dto.GooglePlaceResult;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

// Service for interacting with the Google Places API. Contains methods for searching places using the Google Places API and mapping the results
@Service
public class GooglePlacesService {
    private static final String SEARCH_TEXT_URL = "https://places.googleapis.com/v1/places:searchText";
    // only ask Google for the fields we actually map (required by the New Places API)
    private static final String FIELD_MASK = "places.displayName,places.formattedAddress,places.location,places.types";

    private final RestTemplate restTemplate;
    private final String apiKey;

    // Google API key obtained from application properties
    public GooglePlacesService(RestTemplate restTemplate, @Value("${google.places.api-key}") String apiKey) {
        this.restTemplate = restTemplate;
        this.apiKey = apiKey;
    }

    // Search for places using the Google Places API. Takes a text query and returns a list of matching places
    // Only used by postman for testing, not called by the frontend (which uses the Google Maps JavaScript API directly)
    public List<GooglePlaceResult> search(String query) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Goog-Api-Key", apiKey);
        headers.set("X-Goog-FieldMask", FIELD_MASK);

        Map<String, Object> requestBody = Map.of("textQuery", query);

        ResponseEntity<GooglePlacesResponse> response = restTemplate.exchange(
                SEARCH_TEXT_URL, HttpMethod.POST, new HttpEntity<>(requestBody, headers), GooglePlacesResponse.class);

        GooglePlacesResponse body = response.getBody();
        if (body == null || body.places() == null) {
            return List.of();
        }
        
        return body.places().stream().map(GooglePlaceResult::from).toList();
    }
}
