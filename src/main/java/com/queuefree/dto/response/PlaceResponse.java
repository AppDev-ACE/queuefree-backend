package com.queuefree.dto.response;

import com.queuefree.model.Place;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public record PlaceResponse(
        UUID id,
        String name,
        String address,
        String category,
        BigDecimal lat,
        BigDecimal lng,
        LocalTime opensAt,
        LocalTime closesAt,
        String crowdStatus,
        List<ServiceSummary> services
) {
    public record ServiceSummary(UUID id, String name, int durationMins) {}

    public static PlaceResponse from(Place p) {
        List<ServiceSummary> services = p.getServices() == null ? List.of() :
                p.getServices().stream()
                        .map(s -> new ServiceSummary(s.getId(), s.getName(), s.getDurationMins()))
                        .toList();

        return new PlaceResponse(
                p.getId(), p.getName(), p.getAddress(),
                p.getCategory() != null ? p.getCategory().name() : null,
                p.getLat(), p.getLng(),
                p.getOpensAt(), p.getClosesAt(),
                p.getCrowdStatus() != null ? p.getCrowdStatus().name() : null,
                services
        );
    }
}
