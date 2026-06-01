package com.maybank.favorites.dto;

// Reference for the saved favorite, containing only the id and placeId. 
// Used in the GET /api/favorites/ids endpoint to return a list of the user's favorite place IDs without the full details
public record FavoriteRef(Long id, String placeId) {
}
