package com.maybank.favorites.dto;

import java.util.List;

// Simple view of the Google Places API response, with relevant fields only
public record GooglePlaceResult(
        String name,
        String address,
        double lat,
        double lng,
        List<String> types
) {
    public static GooglePlaceResult from(GooglePlacesResponse.Place place) {
        String name = place.displayName() != null ? place.displayName().text() : null;
        double lat = place.location() != null ? place.location().latitude() : 0;
        double lng = place.location() != null ? place.location().longitude() : 0;
        return new GooglePlaceResult(name, place.formattedAddress(), lat, lng, place.types());
    }
}
