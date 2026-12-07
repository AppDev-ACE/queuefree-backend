package com.queuefree.service;

import com.queuefree.dto.response.PlaceResponse;
import com.queuefree.exception.BookingNotFoundException;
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
        Place.Category parsedCategory = parseCategory(category);

        if ((lat == null) != (lng == null)) {
            throw new IllegalStateException("Both lat and lng must be provided together");
        }

        List<Place> places;
        if (lat != null && lng != null) {
            double radius = radiusKm != null ? radiusKm : 5.0;
            if (radius <= 0) {
                throw new IllegalStateException("radius must be greater than 0");
            }
            if (parsedCategory != null) {
                places = placeRepository.findNearbyByCategory(lat, lng, radius, parsedCategory.name());
            } else {
                places = placeRepository.findNearby(lat, lng, radius);
            }
        } else if (parsedCategory != null) {
            places = placeRepository.findByCategory(parsedCategory);
        } else {
            places = placeRepository.findAll();
        }

        return places.stream().map(PlaceResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public PlaceResponse getPlace(UUID id) {
        return placeRepository.findById(id)
                .map(PlaceResponse::from)
                .orElseThrow(() -> new BookingNotFoundException("Place not found: " + id));
    }

    // Called by CrowdStatusScheduler every 5 minutes
    @Transactional
    public void refreshCrowdStatus(UUID placeId) {
        Place place = placeRepository.findById(placeId)
                .orElseThrow(() -> new BookingNotFoundException("Place not found: " + placeId));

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

    private Place.Category parseCategory(String category) {
        if (category == null || category.isBlank()) {
            return null;
        }
        try {
            return Place.Category.valueOf(category.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException("Invalid category: " + category + ". Allowed: CLINIC, BANK, GOVT, OTHER");
        }
    }
}