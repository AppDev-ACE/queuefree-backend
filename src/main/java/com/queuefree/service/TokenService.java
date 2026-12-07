package com.queuefree.service;

import com.queuefree.dto.response.TokenResponse;
import com.queuefree.exception.BookingNotFoundException;
import com.queuefree.model.Booking;
import com.queuefree.model.Token;
import com.queuefree.model.User;
import com.queuefree.repository.TokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TokenService {

    private final TokenRepository tokenRepository;

    @Transactional
    public Token issueToken(Booking booking) {
        UUID serviceId = booking.getSlot().getPlaceService().getId();
        int sequence = tokenRepository.nextDailySequence(serviceId);

        String prefix = booking.getSlot().getPlaceService().getName()
                .substring(0, 1).toUpperCase();
        String tokenNumber = prefix + "-" + sequence;

        Token token = Token.builder()
                .booking(booking)
                .tokenNumber(tokenNumber)
                .queuePosition(sequence)
                .build();

        return tokenRepository.save(token);
    }

    @Transactional
    public void reissueToken(Booking booking) {
        tokenRepository.findByBookingId(booking.getId()).ifPresent(tokenRepository::delete);
        issueToken(booking);
    }

    @Transactional(readOnly = true)
    public TokenResponse getTokenForBooking(UUID bookingId) {
        Token token = tokenRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Token not found for booking: " + bookingId));

        UUID slotId = token.getBooking().getSlot().getId();
        int durationMins = token.getBooking().getSlot().getPlaceService().getDurationMins();
        long ahead = tokenRepository.countAhead(slotId, token.getQueuePosition());

        return TokenResponse.from(token, ahead, durationMins);
    }

    @Transactional(readOnly = true)
    public TokenResponse getTokenForBooking(UUID bookingId, User requester) {
        Token token = tokenRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Token not found for booking: " + bookingId));

        if (!requester.isAdmin() && !token.getBooking().getUser().getId().equals(requester.getId())) {
            throw new SecurityException("Token does not belong to this user");
        }

        UUID slotId = token.getBooking().getSlot().getId();
        int durationMins = token.getBooking().getSlot().getPlaceService().getDurationMins();
        long ahead = tokenRepository.countAhead(slotId, token.getQueuePosition());

        return TokenResponse.from(token, ahead, durationMins);
    }

    @Transactional(readOnly = true)
    public TokenResponse getLiveStatus(UUID bookingId) {
        return getTokenForBooking(bookingId);
    }
}