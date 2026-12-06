package com.queuefree.repository;

import com.queuefree.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface BookingRepository extends JpaRepository<Booking, UUID> {

    List<Booking> findByUserIdOrderByCreatedAtDesc(UUID userId);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.slot.id = :slotId AND b.status = 'CONFIRMED'")
    long countConfirmedBySlot(@Param("slotId") UUID slotId);
}
