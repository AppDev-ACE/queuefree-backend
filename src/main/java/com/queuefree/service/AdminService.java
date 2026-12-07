package com.queuefree.service;

import com.queuefree.dto.request.CreatePlaceRequest;
import com.queuefree.dto.request.CreateServiceRequest;
import com.queuefree.dto.request.CreateSlotRequest;
import com.queuefree.dto.response.BookingResponse;
import com.queuefree.dto.response.PlaceResponse;
import com.queuefree.dto.response.SlotResponse;
import com.queuefree.dto.response.TokenResponse;
import com.queuefree.exception.BookingNotFoundException;
import com.queuefree.model.*;
import com.queuefree.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final PlaceRepository placeRepository;
    private final PlaceServiceRepository placeServiceRepository;
    private final SlotRepository slotRepository;
    private final BookingRepository bookingRepository;
    private final TokenRepository tokenRepository;
    private final TokenService tokenService;

    @Transactional
    public PlaceResponse createPlace(CreatePlaceRequest req) {
        Place place = Place.builder()
                .name(req.name().trim())
                .address(req.address())
                .category(req.category())
                .lat(req.lat())
                .lng(req.lng())
                .opensAt(req.opensAt())
                .closesAt(req.closesAt())
                .crowdStatus(Place.CrowdStatus.QUIET)
                .build();
        return PlaceResponse.from(placeRepository.save(place));
    }

    @Transactional
    public PlaceResponse addServiceToPlace(UUID placeId, CreateServiceRequest req) {
        Place place = placeRepository.findById(placeId)
                .orElseThrow(() -> new BookingNotFoundException("Place not found: " + placeId));

        com.queuefree.model.PlaceService service = com.queuefree.model.PlaceService.builder()
                .place(place)
                .name(req.name().trim())
                .durationMins(req.durationMins() != null ? req.durationMins() : 15)
                .build();

        placeServiceRepository.save(service);
        return PlaceResponse.from(placeRepository.findById(placeId).orElseThrow());
    }

    @Transactional
    public SlotResponse createSlot(UUID serviceId, CreateSlotRequest req) {
        if (!req.endTime().isAfter(req.startTime())) {
            throw new IllegalStateException("endTime must be after startTime");
        }

        com.queuefree.model.PlaceService service = placeServiceRepository.findById(serviceId)
                .orElseThrow(() -> new BookingNotFoundException("Service not found: " + serviceId));

        Slot slot = Slot.builder()
                .placeService(service)
                .slotDate(req.slotDate())
                .startTime(req.startTime())
                .endTime(req.endTime())
                .capacity(req.capacity())
                .bookedCount(0)
                .build();

        return SlotResponse.from(slotRepository.save(slot));
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getPlaceBookings(UUID placeId, LocalDate date) {
        if (!placeRepository.existsById(placeId)) {
            throw new BookingNotFoundException("Place not found: " + placeId);
        }
        LocalDate targetDate = date != null ? date : LocalDate.now();
        return bookingRepository.findByPlaceAndDate(placeId, targetDate).stream()
                .map(BookingResponse::from)
                .toList();
    }

    @Transactional
    public TokenResponse checkInToken(UUID tokenId) {
        Token token = tokenRepository.findById(tokenId)
                .orElseThrow(() -> new BookingNotFoundException("Token not found: " + tokenId));

        if (token.getBooking().getStatus() != Booking.Status.CONFIRMED) {
            throw new IllegalStateException("Cannot check in a booking with status " + token.getBooking().getStatus());
        }

        if (!token.isCheckedIn()) {
            token.setCheckedIn(true);
            token.setCheckedInAt(LocalDateTime.now());
            tokenRepository.save(token);
            log.info("Admin checked in token {}", token.getTokenNumber());
        }

        return tokenService.getTokenForBooking(token.getBooking().getId());
    }

    @Transactional
    public BookingResponse updateBookingStatus(UUID bookingId, Booking.Status newStatus) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found: " + bookingId));

        Booking.Status previous = booking.getStatus();
        if (previous == newStatus) {
            return BookingResponse.from(booking);
        }

        if (previous == Booking.Status.CONFIRMED && newStatus == Booking.Status.CANCELLED) {
            slotRepository.decrementBookedCount(booking.getSlot().getId());
        }

        booking.setStatus(newStatus);
        return BookingResponse.from(bookingRepository.save(booking));
    }
}