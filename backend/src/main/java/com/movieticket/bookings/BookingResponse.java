package com.movieticket.bookings;

import com.movieticket.showtimes.SeatRecord;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record BookingResponse(UUID id, String status, ShowtimeSummary showtime, List<SeatRecord> seats,
                              long totalAmountPaise, String currency, OffsetDateTime createdAt) {
    public record ShowtimeSummary(UUID id, String movieTitle, OffsetDateTime startsAt,
                                  String theatreName, String screenName) {}
    public record BookingList(List<BookingResponse> items) {}
}
