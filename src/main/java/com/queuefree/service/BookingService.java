package com.queuefree.service;

import com.queuefree.dto.request.BookingRequest;
import com.queuefree.dto.request.RescheduleRequest;
import com.queuefree.dto.response.BookingResponse;
import com.queuefree.exception.BookingNotFoundException;
import com.queuefree.exception.SlotFullException;
import com.queuefree.model.Booking;
import com.queuefree.model.Slot;
import com.queuefree.model.User;
import com.queuefree.repository.BookingRepository;
import com.queuefree.repository.SlotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService {

    private final BookingRepository bookingRepository;
    private final SlotRepository slotRepository;
    private final TokenService tokenService;

    @Transactional
    public BookingResponse createBooking(User user, BookingRequest req) {
        // Atomic increment — if 0 rows updated, slot is full
        int updated = slotRepository.tryIncrementBookedCount(req.slotId());
        if (updated == 0) {
            throw new SlotFullException("Slot " + req.slotId() + " is full");
        }

        Slot slot = slotRepository.findById(req.slotId())
                .orElseThrow(() -> new RuntimeException("Slot not found"));

        // Cancel for free until 1 hour before slot starts
        LocalDateTime slotStart = slot.getSlotDate().atTime(slot.getStartTime());
        LocalDateTime cancelFreeUntil = slotStart.minusHours(1);

        Booking booking = bookingRepository.save(
                Booking.builder()
                        .user(user)
                        .slot(slot)
                        .status(Booking.Status.CONFIRMED)
                        .cancelFreeUntil(cancelFreeUntil)
                        .build()
        );

        // Issue token immediately after booking
        tokenService.issueToken(booking);

        log.info("Booking created: {} for user: {} slot: {}", booking.getId(), user.getId(), slot.getId());
        return BookingResponse.from(booking);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getUserBookings(User user) {
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(BookingResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public BookingResponse getBooking(UUID bookingId, User user) {
        Booking booking = findBookingOwnedByUser(bookingId, user);
        return BookingResponse.from(booking);
    }

    @Transactional
    public void cancelBooking(UUID bookingId, User user) {
        Booking booking = findBookingOwnedByUser(bookingId, user);

        if (booking.getStatus() != Booking.Status.CONFIRMED) {
            throw new IllegalStateException("Only CONFIRMED bookings can be cancelled");
        }

        booking.setStatus(Booking.Status.CANCELLED);
        bookingRepository.save(booking);

        // Release capacity back to the slot
        slotRepository.decrementBookedCount(booking.getSlot().getId());

        log.info("Booking cancelled: {}", bookingId);
    }

    @Transactional
    public BookingResponse reschedule(UUID bookingId, User user, RescheduleRequest req) {
        Booking booking = findBookingOwnedByUser(bookingId, user);

        if (booking.getStatus() != Booking.Status.CONFIRMED) {
            throw new IllegalStateException("Only CONFIRMED bookings can be rescheduled");
        }

        // Try to claim the new slot
        int updated = slotRepository.tryIncrementBookedCount(req.newSlotId());
        if (updated == 0) {
            throw new SlotFullException("New slot " + req.newSlotId() + " is full");
        }

        // Release old slot
        slotRepository.decrementBookedCount(booking.getSlot().getId());

        Slot newSlot = slotRepository.findById(req.newSlotId())
                .orElseThrow(() -> new RuntimeException("New slot not found"));

        LocalDateTime newSlotStart = newSlot.getSlotDate().atTime(newSlot.getStartTime());
        booking.setSlot(newSlot);
        booking.setCancelFreeUntil(newSlotStart.minusHours(1));
        bookingRepository.save(booking);

        // Reissue token with updated position
        tokenService.reissueToken(booking);

        log.info("Booking rescheduled: {} → slot: {}", bookingId, req.newSlotId());
        return BookingResponse.from(booking);
    }

    private Booking findBookingOwnedByUser(UUID bookingId, User user) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found: " + bookingId));

        if (!booking.getUser().getId().equals(user.getId())) {
            throw new SecurityException("Booking does not belong to this user");
        }
        return booking;
    }
}
