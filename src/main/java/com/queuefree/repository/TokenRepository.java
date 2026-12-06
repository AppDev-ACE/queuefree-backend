package com.queuefree.repository;

import com.queuefree.model.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface TokenRepository extends JpaRepository<Token, UUID> {

    Optional<Token> findByBookingId(UUID bookingId);

    // Count people ahead in the same slot (not yet checked in, confirmed booking)
    @Query("""
            SELECT COUNT(t) FROM Token t
            JOIN t.booking b
            WHERE b.slot.id = :slotId
            AND t.queuePosition < :position
            AND t.checkedIn = false
            AND b.status = 'CONFIRMED'
            """)
    long countAhead(@Param("slotId") UUID slotId, @Param("position") int position);

    // Next daily sequence number for a place-service (resets each day)
    @Query(value = """
            SELECT COUNT(t.id) + 1
            FROM tokens t
            JOIN bookings b ON t.booking_id = b.id
            JOIN slots s ON b.slot_id = s.id
            WHERE s.place_service_id = :serviceId
            AND s.slot_date = CURRENT_DATE
            """, nativeQuery = true)
    int nextDailySequence(@Param("serviceId") UUID serviceId);
}
