package com.queuefree.dto.response;

import com.queuefree.model.Slot;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record SlotResponse(
        UUID id,
        LocalDate slotDate,
        LocalTime startTime,
        LocalTime endTime,
        int capacity,
        int bookedCount,
        int spotsLeft,
        boolean full
) {
    public static SlotResponse from(Slot s) {
        return new SlotResponse(
                s.getId(), s.getSlotDate(), s.getStartTime(), s.getEndTime(),
                s.getCapacity(), s.getBookedCount(), s.spotsLeft(), s.isFull()
        );
    }
}
