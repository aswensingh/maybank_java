package com.maybank.favorites.service;

import com.maybank.favorites.dto.FavoriteRef;
import com.maybank.favorites.dto.FavoriteRequest;
import com.maybank.favorites.exception.ResourceNotFoundException;
import com.maybank.favorites.model.FavoritePlace;
import com.maybank.favorites.repository.FavoriteRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Service layer for managing favorite places. Contains business logic for creating, retrieving, updating, and deleting favorite places
// The service interacts with the FavoriteRepository to perform database operations and applies any necessary business rules or transformations to the data
@Service
public class FavoriteService {

    private final FavoriteRepository repository;

    public FavoriteService(FavoriteRepository repository) {
        this.repository = repository;
    }

    // Create a new favorite place. If a place with the same placeId already exists, return the existing one instead of creating a duplicate.
    @Transactional
    public FavoritePlace create(FavoriteRequest request) {
        Optional<FavoritePlace> existing = repository.findByPlaceId(request.placeId()); // the same place can be favorited from different searches
        if (existing.isPresent()) {
            return existing.get();
        }

        return repository.save(toEntity(request)); // if doesn't exist, create a new one and save to the database
    }

    // List favorite places, filtered by map provider (source) and paginated
    @Transactional(readOnly = true)
    public Page<FavoritePlace> list(String source, Pageable pageable) {
        return repository.findBySource(blankToNull(source), pageable);
    }

    // List of all favorite place references (id + placeId). Used for the "already favorited" markers.
    @Transactional(readOnly = true)
    public List<FavoriteRef> refs(String source) {
        return repository.findRefs(blankToNull(source));
    }

    // Get a single favorite place by its id
    @Transactional(readOnly = true)
    public FavoritePlace get(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Favorite " + id + " not found"));
    }

    // Update an existing favorite place by its id
    @Transactional
    public FavoritePlace update(Long id, FavoriteRequest request) {
        FavoritePlace place = get(id);
        place.setName(request.name());
        place.setAddress(request.address());
        place.setLat(request.lat());
        place.setLng(request.lng());
        place.setBoundary(request.boundary());
        place.setRating(request.rating());
        place.setUserRatingsTotal(request.userRatingsTotal());
        place.setPhotoUrl(request.photoUrl());
        return repository.save(place);
    }

    // Delete a favorite place by its id
    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Favorite " + id + " not found");
        }
        repository.deleteById(id);
    }

    // Convert a FavoriteRequest DTO to a FavoritePlace entity for saving to the database
    @NonNull
    private FavoritePlace toEntity(FavoriteRequest request) {
        FavoritePlace place = new FavoritePlace();
        place.setPlaceId(request.placeId());
        place.setName(request.name());
        place.setAddress(request.address());
        place.setLat(request.lat());
        place.setLng(request.lng());
        // default to OSM for older clients that don't send a provider
        place.setSource(request.source() == null || request.source().isBlank() ? "osm" : request.source());
        place.setBoundary(request.boundary());
        place.setRating(request.rating());
        place.setUserRatingsTotal(request.userRatingsTotal());
        place.setPhotoUrl(request.photoUrl());
        return place;
    }

    // treat a missing/blank source filter as "no filter" (all providers)
    private static String blankToNull(String source) {
        return (source == null || source.isBlank()) ? null : source;
    }
}
