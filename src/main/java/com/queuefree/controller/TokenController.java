package com.queuefree.controller;

import com.queuefree.dto.response.TokenResponse;
import com.queuefree.model.User;
import com.queuefree.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/tokens")
@RequiredArgsConstructor
public class TokenController {

    private final TokenService tokenService;

    // GET /api/tokens/{bookingId}
    @GetMapping("/{bookingId}")
    public ResponseEntity<TokenResponse> getToken(
            @PathVariable UUID bookingId,
            @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(tokenService.getTokenForBooking(bookingId, user));
    }
}