package com.queuefree.controller;

import com.queuefree.dto.request.*;
import com.queuefree.dto.response.*;
import com.queuefree.service.AdminService;
import com.queuefree.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final UserService userService;

    // ── Places, Services & Slots Management ──────────────────────────────────

    @PostMapping("/places")
    public ResponseEntity<PlaceResponse> createPlace(@Valid @RequestBody CreatePlaceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createPlace(request));
    }

    @PostMapping("/places/{placeId}/services")
    public ResponseEntity<PlaceResponse> addService(
            @PathVariable UUID placeId,
            @Valid @RequestBody CreateServiceRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.addServiceToPlace(placeId, request));
    }

    @PostMapping("/services/{serviceId}/slots")
    public ResponseEntity<SlotResponse> createSlot(
            @PathVariable UUID serviceId,
            @Valid @RequestBody CreateSlotRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createSlot(serviceId, request));
    }

    // ── Queue & Booking Operations ───────────────────────────────────────────

    @GetMapping("/places/{placeId}/bookings")
    public ResponseEntity<List<BookingResponse>> getPlaceBookings(
            @PathVariable UUID placeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(adminService.getPlaceBookings(placeId, date));
    }

    @PostMapping("/tokens/{tokenId}/check-in")
    public ResponseEntity<TokenResponse> checkInToken(@PathVariable UUID tokenId) {
        return ResponseEntity.ok(adminService.checkInToken(tokenId));
    }

    @PatchMapping("/bookings/{bookingId}/status")
    public ResponseEntity<BookingResponse> updateBookingStatus(
            @PathVariable UUID bookingId,
            @Valid @RequestBody UpdateBookingStatusRequest request
    ) {
        return ResponseEntity.ok(adminService.updateBookingStatus(bookingId, request.status()));
    }

    // ── User Role Management ─────────────────────────────────────────────────

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> listUsers() {
        return ResponseEntity.ok(userService.listAllUsers());
    }

    @PatchMapping("/users/{userId}/role")
    public ResponseEntity<UserResponse> updateUserRole(
            @PathVariable UUID userId,
            @Valid @RequestBody UpdateUserRoleRequest request
    ) {
        return ResponseEntity.ok(userService.updateUserRole(userId, request.role()));
    }
}
