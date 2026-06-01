package com.maybank.favorites.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record FavoriteRequest(
        @NotBlank String placeId,
        @NotBlank String name,
        String address,
        @NotNull Double lat,
        @NotNull Double lng,
        String source, // map provider data source (osm / google)
        String boundary, // GeoJSON polygon as a JSON string (OSM only); optional
        Double rating, // Google place rating, e.g. 4.5 (Google only); optional
        Integer userRatingsTotal, // number of Google ratings behind the rating (Google only); optional
        String photoUrl // Google place photo URL (Google only); optional
) {
}
