package com.queuefree.repository;

import com.queuefree.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface BookingRepository extends JpaRepository<Booking, UUID> {

    List<Booking> findByUserIdOrderByCreatedAtDesc(UUID userId);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.slot.id = :slotId AND b.status = 'CONFIRMED'")
    long countConfirmedBySlot(@Param("slotId") UUID slotId);

    @Query("""
            SELECT b FROM Booking b
            WHERE b.slot.placeService.place.id = :placeId
              AND b.slot.slotDate = :date
            ORDER BY b.slot.startTime ASC, b.createdAt ASC
            """)
    List<Booking> findByPlaceAndDate(@Param("placeId") UUID placeId, @Param("date") LocalDate date);
}