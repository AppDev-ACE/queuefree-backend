package com.queuefree.repository;

import com.queuefree.model.PlaceService;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PlaceServiceRepository extends JpaRepository<PlaceService, UUID> {
    List<PlaceService> findByPlaceId(UUID placeId);
}
