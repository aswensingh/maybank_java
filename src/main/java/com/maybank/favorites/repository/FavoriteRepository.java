package com.maybank.favorites.repository;

import com.maybank.favorites.dto.FavoriteRef;
import com.maybank.favorites.model.FavoritePlace;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// Spring Data JPA repository for managing FavoritePlace entities. Provides methods for CRUD operations and custom queries.
// Data access layer that abstracts away the database interactions, allowing the service layer to work with FavoritePlace objects without SQL
public interface FavoriteRepository extends JpaRepository<FavoritePlace, Long> {

    // Find a favorite place by its unique placeId, which is provided by the map provider (OSM / Google)
    Optional<FavoritePlace> findByPlaceId(String placeId); 

    // One page of favorites, optionally filtered by map provider (source)
    @Query("select f from FavoritePlace f where :source is null or f.source = :source")
    Page<FavoritePlace> findBySource(@Param("source") String source, Pageable pageable);

    // Every saved place's id + placeId for a provider, used for the "already favorited" markers.
    @Query("select new com.maybank.favorites.dto.FavoriteRef(f.id, f.placeId) "
            + "from FavoritePlace f where :source is null or f.source = :source")
    List<FavoriteRef> findRefs(@Param("source") String source);

    /* Note: The @Query strings are JPQL, not SQL. Queries Java objects: FavoritePlace is the class name, f.source is a field. 
    Hibernate then translates that JPQL into real SQL for MSSQL (FavoritePlace → the favorite_places table, f.source → the source column). 
    So staying in "Java terms" and never need to hand-write SQL. 
    
    FavoriteService receives the repository through its constructor and calls these methods, the repository is the boundary between 
    the business logic and the database.*/
}
