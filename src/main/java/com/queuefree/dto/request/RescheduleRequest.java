package com.queuefree.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record RescheduleRequest(
        @NotNull(message = "newSlotId is required")
        UUID newSlotId
) {}
