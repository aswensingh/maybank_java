package com.maybank.favorites.dto;

import com.maybank.favorites.model.FavoritePlace;
import java.time.Instant;

// Full details of a saved favorite place, returned by GET /api/favorites and POST /api/favorites.
public record FavoriteResponse(
        Long id,
        String placeId,
        String name,
        String address,
        double lat,
        double lng,
        String source,
        String boundary,
        Double rating,
        Integer userRatingsTotal,
        String photoUrl,
        Instant createdAt
) {
    // Factory method to create a FavoriteResponse from a FavoritePlace entity. This converts the internal data model to the API response format.
    public static FavoriteResponse from(FavoritePlace place) {
        return new FavoriteResponse(
                place.getId(),
                place.getPlaceId(),
                place.getName(),
                place.getAddress(),
                place.getLat(),
                place.getLng(),
                place.getSource(),
                place.getBoundary(),
                place.getRating(),
                place.getUserRatingsTotal(),
                place.getPhotoUrl(),
                place.getCreatedAt()
        );
    }
}
