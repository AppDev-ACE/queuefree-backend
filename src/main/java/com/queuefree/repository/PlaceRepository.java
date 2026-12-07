package com.queuefree.repository;

import com.queuefree.model.Place;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface PlaceRepository extends JpaRepository<Place, UUID> {

    List<Place> findByCategory(Place.Category category);

    // Haversine distance filter — radius in km, ordered nearest-first
    @Query(value = """
            SELECT * FROM places
            WHERE lat IS NOT NULL AND lng IS NOT NULL
              AND (
                6371 * acos(
                  LEAST(1.0, GREATEST(-1.0,
                    cos(radians(:lat)) * cos(radians(lat))
                    * cos(radians(lng) - radians(:lng))
                    + sin(radians(:lat)) * sin(radians(lat))
                  ))
                )
              ) <= :radiusKm
            ORDER BY (
              6371 * acos(
                LEAST(1.0, GREATEST(-1.0,
                  cos(radians(:lat)) * cos(radians(lat))
                  * cos(radians(lng) - radians(:lng))
                  + sin(radians(:lat)) * sin(radians(lat))
                ))
              )
            ) ASC
            """, nativeQuery = true)
    List<Place> findNearby(
            @Param("lat") double lat,
            @Param("lng") double lng,
            @Param("radiusKm") double radiusKm
    );

    @Query(value = """
            SELECT * FROM places
            WHERE category = CAST(:category AS place_category)
              AND lat IS NOT NULL AND lng IS NOT NULL
              AND (
                6371 * acos(
                  LEAST(1.0, GREATEST(-1.0,
                    cos(radians(:lat)) * cos(radians(lat))
                    * cos(radians(lng) - radians(:lng))
                    + sin(radians(:lat)) * sin(radians(lat))
                  ))
                )
              ) <= :radiusKm
            ORDER BY (
              6371 * acos(
                LEAST(1.0, GREATEST(-1.0,
                  cos(radians(:lat)) * cos(radians(lat))
                  * cos(radians(lng) - radians(:lng))
                  + sin(radians(:lat)) * sin(radians(lat))
                ))
              )
            ) ASC
            """, nativeQuery = true)
    List<Place> findNearbyByCategory(
            @Param("lat") double lat,
            @Param("lng") double lng,
            @Param("radiusKm") double radiusKm,
            @Param("category") String category
    );
}