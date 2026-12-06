package com.queuefree.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record BookingRequest(
        @NotNull(message = "slotId is required")
        UUID slotId,

        @NotNull(message = "placeServiceId is required")
        UUID placeServiceId
) {}
