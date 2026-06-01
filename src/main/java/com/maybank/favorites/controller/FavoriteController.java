package com.maybank.favorites.controller;

import com.maybank.favorites.dto.FavoriteRef;
import com.maybank.favorites.dto.FavoriteRequest;
import com.maybank.favorites.dto.FavoriteResponse;
import com.maybank.favorites.service.FavoriteService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// This controller class handles HTTP requests related to location favorites
@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService service; // Service layer for handling business logic related to favorites

    public FavoriteController(FavoriteService service) {
        this.service = service;
    }

    // This endpoint creates a new favorite location
    @PostMapping
    public ResponseEntity<FavoriteResponse> create(@Valid @RequestBody FavoriteRequest request) {
        FavoriteResponse saved = FavoriteResponse.from(service.create(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // This endpoint lists favorite locations (requirement #6: Explore 1 GET method api with Pagination (Each Page 10 records))
    // Optional source=osm|google filters by map provider so each provider paginates independently.
    @GetMapping
    public Page<FavoriteResponse> list(
            @RequestParam(required = false) String source,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.list(source, pageable).map(FavoriteResponse::from);
    }

    // This endpoint returns just the id + placeId of every saved favorite for a provider.
    // Currently we uses it to show the "already favorited" heart without loading full records.
    @GetMapping("/ids")
    public List<FavoriteRef> ids(@RequestParam(required = false) String source) {
        return service.refs(source);
    }

    // This endpoint retrieves a favorite location by its ID
    @GetMapping("/{id}")
    public FavoriteResponse get(@PathVariable Long id) {
        return FavoriteResponse.from(service.get(id));
    }

    // This endpoint updates a favorite location by its ID
    @PutMapping("/{id}")
    public FavoriteResponse update(@PathVariable Long id, @Valid @RequestBody FavoriteRequest request) {
        return FavoriteResponse.from(service.update(id, request));
    }

    // This endpoint deletes a favorite location by its ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
