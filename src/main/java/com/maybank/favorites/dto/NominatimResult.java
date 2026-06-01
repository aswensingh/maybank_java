package com.maybank.favorites.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

// Returned by the Nominatim search API (lat/lon come back as strings)
@JsonIgnoreProperties(ignoreUnknown = true)
public record NominatimResult(
        @JsonProperty("display_name") String displayName,
        String lat,
        String lon,
        String type
) {
}
