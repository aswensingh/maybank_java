package com.maybank.favorites.dto;

import java.time.Instant;

// Standardized error response structure for API errors
public record ApiError(
        int status,
        String error,
        String message,
        Instant timestamp
) {
}
