package com.queuefree.controller;

import com.queuefree.dto.response.TokenResponse;
import com.queuefree.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/tokens")
@RequiredArgsConstructor
public class TokenController {

    private final TokenService tokenService;

    // GET /api/tokens/{bookingId}
    // Returns token number, QR data, current position, and ETA
    @GetMapping("/{bookingId}")
    public ResponseEntity<TokenResponse> getToken(@PathVariable UUID bookingId) {
        return ResponseEntity.ok(tokenService.getTokenForBooking(bookingId));
    }
}
