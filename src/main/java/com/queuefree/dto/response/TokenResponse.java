package com.queuefree.dto.response;

import com.queuefree.model.Token;

import java.util.UUID;

public record TokenResponse(
        UUID tokenId,
        UUID bookingId,
        String tokenNumber,
        int queuePosition,
        long peopleAhead,
        int etaMinutes,
        boolean checkedIn,
        String qrData         // e.g. "QUEUEFREE:bookingId:tokenNumber"
) {
    public static TokenResponse from(Token t, long ahead, int durationMins) {
        int eta = (int) (ahead * durationMins);
        String qrData = "QUEUEFREE:" + t.getBooking().getId() + ":" + t.getTokenNumber();

        return new TokenResponse(
                t.getId(),
                t.getBooking().getId(),
                t.getTokenNumber(),
                t.getQueuePosition() != null ? t.getQueuePosition() : 0,
                ahead,
                eta,
                t.isCheckedIn(),
                qrData
        );
    }
}
