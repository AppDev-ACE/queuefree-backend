package com.queuefree.repository;

import com.queuefree.model.Slot;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SlotRepository extends JpaRepository<Slot, UUID> {

    List<Slot> findByPlaceServiceIdAndSlotDateOrderByStartTime(UUID placeServiceId, LocalDate date);

    // Lock the row before booking to prevent race conditions
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Slot s WHERE s.id = :id")
    Optional<Slot> findByIdForUpdate(@Param("id") UUID id);

    // Atomically increment booked_count only if capacity allows
    @Modifying
    @Query(value = """
            UPDATE slots
            SET booked_count = booked_count + 1
            WHERE id = :id AND booked_count < capacity
            """, nativeQuery = true)
    int tryIncrementBookedCount(@Param("id") UUID id);

    @Modifying
    @Query(value = """
            UPDATE slots
            SET booked_count = booked_count - 1
            WHERE id = :id AND booked_count > 0
            """, nativeQuery = true)
    int decrementBookedCount(@Param("id") UUID id);

    // For crowd status computation: slots active in next 2 hours
    @Query(value = """
            SELECT s.* FROM slots s
            JOIN place_services ps ON s.place_service_id = ps.id
            WHERE ps.place_id = :placeId
            AND s.slot_date = CURRENT_DATE
            AND s.start_time BETWEEN CURRENT_TIME AND CURRENT_TIME + INTERVAL '2 hours'
            """, nativeQuery = true)
    List<Slot> findActiveSlotsByPlace(@Param("placeId") UUID placeId);
}
