package com.queuefree.repository;

import com.queuefree.model.Place;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface PlaceRepository extends JpaRepository<Place, UUID> {

    List<Place> findByCategory(Place.Category category);

    // Haversine distance filter — radius in km
    @Query(value = """
            SELECT * FROM places
            WHERE (
              6371 * acos(
                cos(radians(:lat)) * cos(radians(lat))
                * cos(radians(lng) - radians(:lng))
                + sin(radians(:lat)) * sin(radians(lat))
              )
            ) <= :radiusKm
            ORDER BY (
              6371 * acos(
                cos(radians(:lat)) * cos(radians(lat))
                * cos(radians(lng) - radians(:lng))
                + sin(radians(:lat)) * sin(radians(lat))
              )
            )
            """, nativeQuery = true)
    List<Place> findNearby(
            @Param("lat") double lat,
            @Param("lng") double lng,
            @Param("radiusKm") double radiusKm
    );

    @Query(value = """
            SELECT * FROM places
            WHERE category = CAST(:category AS place_category)
            AND (
              6371 * acos(
                cos(radians(:lat)) * cos(radians(lat))
                * cos(radians(lng) - radians(:lng))
                + sin(radians(:lat)) * sin(radians(lat))
              )
            ) <= :radiusKm
            """, nativeQuery = true)
    List<Place> findNearbyByCategory(
            @Param("lat") double lat,
            @Param("lng") double lng,
            @Param("radiusKm") double radiusKm,
            @Param("category") String category
    );
}
