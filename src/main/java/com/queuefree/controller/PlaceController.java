package com.queuefree.controller;

import com.queuefree.dto.response.PlaceResponse;
import com.queuefree.service.PlaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/places")
@RequiredArgsConstructor
public class PlaceController {

    private final PlaceService placeService;

    // GET /api/places?lat=13.085&lng=80.210&radius=5&category=CLINIC
    @GetMapping
    public ResponseEntity<List<PlaceResponse>> listPlaces(
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng,
            @RequestParam(required = false) Double radius,
            @RequestParam(required = false) String category
    ) {
        return ResponseEntity.ok(placeService.findPlaces(lat, lng, radius, category));
    }

    // GET /api/places/{id}
    @GetMapping("/{id}")
    public ResponseEntity<PlaceResponse> getPlace(@PathVariable UUID id) {
        return ResponseEntity.ok(placeService.getPlace(id));
    }
}