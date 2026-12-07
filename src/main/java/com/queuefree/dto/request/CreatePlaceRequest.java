package com.queuefree.dto.request;

import com.queuefree.model.Place;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalTime;

public record CreatePlaceRequest(
        @NotBlank @Size(max = 200) String name,
        @Size(max = 500) String address,
        @NotNull Place.Category category,
        BigDecimal lat,
        BigDecimal lng,
        LocalTime opensAt,
        LocalTime closesAt
) {}