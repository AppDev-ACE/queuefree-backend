package com.queuefree.dto.response;

import com.queuefree.model.Booking;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

public record BookingResponse(
        UUID id,
        String status,
        LocalDateTime cancelFreeUntil,
        LocalDateTime createdAt,
        SlotDetail slot
) {
    public record SlotDetail(
            UUID slotId,
            LocalDate slotDate,
            LocalTime startTime,
            LocalTime endTime,
            String placeName,
            String serviceName
    ) {}

    public static BookingResponse from(Booking b) {
        var slot = b.getSlot();
        var service = slot.getPlaceService();
        var place = service.getPlace();

        return new BookingResponse(
                b.getId(),
                b.getStatus().name(),
                b.getCancelFreeUntil(),
                b.getCreatedAt(),
                new SlotDetail(
                        slot.getId(),
                        slot.getSlotDate(),
                        slot.getStartTime(),
                        slot.getEndTime(),
                        place.getName(),
                        service.getName()
                )
        );
    }
}
