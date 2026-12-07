package com.queuefree.controller;

import com.queuefree.dto.response.SlotResponse;
import com.queuefree.service.SlotService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/places/{placeId}/services/{serviceId}/slots")
@RequiredArgsConstructor
public class SlotController {

    private final SlotService slotService;

    // GET /api/places/{placeId}/services/{serviceId}/slots?date=2026-12-07
    @GetMapping
    public ResponseEntity<List<SlotResponse>> getSlots(
            @PathVariable UUID placeId,
            @PathVariable UUID serviceId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(slotService.getSlotsForService(placeId, serviceId, date));
    }
}