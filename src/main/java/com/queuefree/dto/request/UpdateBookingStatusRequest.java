package com.queuefree.dto.request;

import com.queuefree.model.Booking;
import jakarta.validation.constraints.NotNull;

public record UpdateBookingStatusRequest(
        @NotNull Booking.Status status
) {}