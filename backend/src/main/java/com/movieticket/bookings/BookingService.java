package com.movieticket.bookings;

import com.movieticket.auth.UserRecord;
import com.movieticket.auth.UserRepository;
import com.movieticket.showtimes.ShowtimeRecord;
import com.movieticket.showtimes.ShowtimeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.UUID;

@Service
public class BookingService {
    private final UserRepository users;
    private final ShowtimeRepository showtimes;
    private final BookingRepository bookings;
    private final JdbcTemplate jdbc;

    public BookingService(UserRepository users, ShowtimeRepository showtimes,
                          BookingRepository bookings, JdbcTemplate jdbc) {
        this.users = users;
        this.showtimes = showtimes;
        this.bookings = bookings;
        this.jdbc = jdbc;
    }

    @Transactional
    public BookingResponse create(String email, UUID showtimeId, List<UUID> requestedSeatIds) {
        if (requestedSeatIds == null || requestedSeatIds.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Select at least one seat.");
        }
        if (new HashSet<>(requestedSeatIds).size() != requestedSeatIds.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A seat can only be selected once.");
        }

        UserRecord user = users.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account no longer exists."));
        ShowtimeRecord showtime = showtimes.findById(showtimeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Showtime not found."));
        UUID screenId = jdbc.queryForObject("SELECT screen_id FROM showtimes WHERE id = ?",
                UUID.class, showtimeId);

        for (UUID seatId : requestedSeatIds) {
            Integer validSeat = jdbc.queryForObject(
                    "SELECT count(*) FROM seats WHERE id = ? AND screen_id = ?",
                    Integer.class, seatId, screenId);
            if (validSeat == null || validSeat == 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "A selected seat does not belong to this showtime.");
            }
            if (bookings.isSeatAlreadyBooked(showtimeId, seatId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "A requested seat is no longer available. Refresh the seat map.");
            }
        }

        long totalAmount = Math.multiplyExact((long) showtime.pricePerSeatPaise(), requestedSeatIds.size());
        UUID bookingId = UUID.randomUUID();
        bookings.create(bookingId, user.id(), showtimeId, totalAmount);
        for (UUID seatId : requestedSeatIds) {
            bookings.addSeat(bookingId, showtimeId, seatId, showtime.pricePerSeatPaise());
        }
        return bookings.findForUser(user.id()).stream()
                .filter(booking -> booking.id().equals(bookingId))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Created booking could not be loaded."));
    }

    public List<BookingResponse> findForUser(String email) {
        UserRecord user = users.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account no longer exists."));
        return bookings.findForUser(user.id());
    }
}
