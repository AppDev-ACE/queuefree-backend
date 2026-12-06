package com.queuefree.service;

import com.queuefree.dto.response.PlaceResponse;
import com.queuefree.model.Place;
import com.queuefree.repository.PlaceRepository;
import com.queuefree.repository.SlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PlaceService {

    private final PlaceRepository placeRepository;
    private final SlotRepository slotRepository;

    @Transactional(readOnly = true)
    public List<PlaceResponse> findPlaces(Double lat, Double lng, Double radiusKm, String category) {
        List<Place> places;

        if (lat != null && lng != null) {
            double radius = radiusKm != null ? radiusKm : 5.0;
            if (category != null && !category.isBlank()) {
                places = placeRepository.findNearbyByCategory(lat, lng, radius, category.toUpperCase());
            } else {
                places = placeRepository.findNearby(lat, lng, radius);
            }
        } else if (category != null && !category.isBlank()) {
            places = placeRepository.findByCategory(Place.Category.valueOf(category.toUpperCase()));
        } else {
            places = placeRepository.findAll();
        }

        return places.stream().map(PlaceResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public PlaceResponse getPlace(UUID id) {
        return placeRepository.findById(id)
                .map(PlaceResponse::from)
                .orElseThrow(() -> new RuntimeException("Place not found: " + id));
    }

    // Called by CrowdStatusScheduler every 5 minutes
    @Transactional
    public void refreshCrowdStatus(UUID placeId) {
        Place place = placeRepository.findById(placeId)
                .orElseThrow();

        List<com.queuefree.model.Slot> activeSlots = slotRepository.findActiveSlotsByPlace(placeId);

        if (activeSlots.isEmpty()) {
            place.setCrowdStatus(Place.CrowdStatus.QUIET);
        } else {
            double avgFill = activeSlots.stream()
                    .mapToDouble(s -> (double) s.getBookedCount() / s.getCapacity())
                    .average()
                    .orElse(0);

            if (avgFill < 0.3) place.setCrowdStatus(Place.CrowdStatus.QUIET);
            else if (avgFill < 0.7) place.setCrowdStatus(Place.CrowdStatus.MODERATE);
            else place.setCrowdStatus(Place.CrowdStatus.BUSY);
        }

        placeRepository.save(place);
    }
}
