package com.maybank.favorites.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

// @JsonIgnoreProperties(ignoreUnknown = true) to avoid deserialization errors if Google adds new fields - searchText endpoint
@JsonIgnoreProperties(ignoreUnknown = true)
public record GooglePlacesResponse(List<Place> places) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Place(
            DisplayName displayName,
            String formattedAddress,
            Location location,
            List<String> types
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DisplayName(String text, String languageCode) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Location(double latitude, double longitude) {
    }
}
