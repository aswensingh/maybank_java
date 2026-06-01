package com.maybank.favorites.dto;

// OpenStreetMap Nominatim API response, with relevant fields only. This is used to return search results from OSM
public record OpenStreetMapPlaceResult(
        String displayName,
        double lat,
        double lng,
        String type
) {
    public static OpenStreetMapPlaceResult from(NominatimResult result) {
        return new OpenStreetMapPlaceResult(
                result.displayName(),
                Double.parseDouble(result.lat()),
                Double.parseDouble(result.lon()),
                result.type()
        );
    }
}
