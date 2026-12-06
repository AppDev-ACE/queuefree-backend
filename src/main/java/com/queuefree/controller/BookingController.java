package com.queuefree.controller;

import com.queuefree.dto.request.BookingRequest;
import com.queuefree.dto.request.RescheduleRequest;
import com.queuefree.dto.response.BookingResponse;
import com.queuefree.model.User;
import com.queuefree.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    // POST /api/bookings
    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody BookingRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bookingService.createBooking(user, request));
    }

    // GET /api/bookings
    @GetMapping
    public ResponseEntity<List<BookingResponse>> getUserBookings(
            @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(bookingService.getUserBookings(user));
    }

    // GET /api/bookings/{id}
    @GetMapping("/{id}")
    public ResponseEntity<BookingResponse> getBooking(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(bookingService.getBooking(id, user));
    }

    // DELETE /api/bookings/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelBooking(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user
    ) {
        bookingService.cancelBooking(id, user);
        return ResponseEntity.noContent().build();
    }

    // PATCH /api/bookings/{id}/reschedule
    @PatchMapping("/{id}/reschedule")
    public ResponseEntity<BookingResponse> reschedule(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user,
            @Valid @RequestBody RescheduleRequest request
    ) {
        return ResponseEntity.ok(bookingService.reschedule(id, user, request));
    }
}
