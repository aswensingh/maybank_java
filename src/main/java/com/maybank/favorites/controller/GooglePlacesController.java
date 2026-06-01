package com.maybank.favorites.controller;

import com.maybank.favorites.dto.GooglePlaceResult;
import com.maybank.favorites.service.GooglePlacesService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/places/google")
public class GooglePlacesController {

    private final GooglePlacesService service;

    public GooglePlacesController(GooglePlacesService service) {
        this.service = service;
    }

    // This endpoint calls the Google Places API (New) - Requirement #7 (an API that nests a call to a third-party API)
    @GetMapping
    public List<GooglePlaceResult> search(@RequestParam String query) {
        return service.search(query);
    }
}
