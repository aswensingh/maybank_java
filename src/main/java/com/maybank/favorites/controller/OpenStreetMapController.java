package com.maybank.favorites.controller;

import com.maybank.favorites.dto.OpenStreetMapPlaceResult;
import com.maybank.favorites.service.OpenStreetMapService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/places/osm")
public class OpenStreetMapController {

    private final OpenStreetMapService service;

    // Constructor injection of the OpenStreetMapService dependency
    public OpenStreetMapController(OpenStreetMapService service) {
        this.service = service;
    }

    // Requirement #7 (an API that nests a call to a third-party API)
    // OpenStreetMapService → OpenStreetMap Nominatim API
    @GetMapping
    public List<OpenStreetMapPlaceResult> search(@RequestParam String query) {
        return service.search(query);
    }
}
