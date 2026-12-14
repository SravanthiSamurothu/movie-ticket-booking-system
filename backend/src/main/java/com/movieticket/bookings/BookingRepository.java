package com.movieticket.bookings;

import com.movieticket.showtimes.SeatRecord;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Repository
public class BookingRepository {
    private final JdbcTemplate jdbc;

    public BookingRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void create(UUID bookingId, UUID userId, UUID showtimeId, long totalAmountPaise) {
        jdbc.update("""
                INSERT INTO bookings (id, user_id, showtime_id, status, total_amount_paise)
                VALUES (?, ?, ?, 'CONFIRMED', ?)
                """, bookingId, userId, showtimeId, totalAmountPaise);
    }

    public void addSeat(UUID bookingId, UUID showtimeId, UUID seatId, int pricePaise) {
        jdbc.update("""
                INSERT INTO booking_seats (id, booking_id, showtime_id, seat_id, price_paise)
                VALUES (?, ?, ?, ?, ?)
                """, UUID.randomUUID(), bookingId, showtimeId, seatId, pricePaise);
    }

    public boolean isSeatAlreadyBooked(UUID showtimeId, UUID seatId) {
        Integer count = jdbc.queryForObject(
                "SELECT count(*) FROM booking_seats WHERE showtime_id = ? AND seat_id = ?",
                Integer.class, showtimeId, seatId);
        return count != null && count > 0;
    }

    public List<BookingResponse> findForUser(UUID userId) {
        List<BookingHeader> headers = jdbc.query("""
                SELECT b.id, b.status, b.total_amount_paise, b.created_at,
                       st.id AS showtime_id, st.starts_at, m.title AS movie_title,
                       t.name AS theatre_name, sc.name AS screen_name
                FROM bookings b
                JOIN showtimes st ON st.id = b.showtime_id
                JOIN movies m ON m.id = st.movie_id
                JOIN screens sc ON sc.id = st.screen_id
                JOIN theatres t ON t.id = sc.theatre_id
                WHERE b.user_id = ?
                ORDER BY b.created_at DESC
                """, (result, rowNumber) -> new BookingHeader(
                result.getObject("id", UUID.class), result.getString("status"),
                result.getLong("total_amount_paise"), result.getObject("created_at", OffsetDateTime.class),
                result.getObject("showtime_id", UUID.class), result.getObject("starts_at", OffsetDateTime.class),
                result.getString("movie_title"), result.getString("theatre_name"), result.getString("screen_name")),
                userId);

        List<BookingResponse> bookings = new ArrayList<>();
        for (BookingHeader header : headers) {
            List<SeatRecord> seats = jdbc.query("""
                    SELECT s.id, s.row_label, s.seat_number, s.seat_type, 'booked' AS status
                    FROM booking_seats bs
                    JOIN seats s ON s.id = bs.seat_id
                    WHERE bs.booking_id = ?
                    ORDER BY s.row_label, s.seat_number
                    """, (result, rowNumber) -> new SeatRecord(
                    result.getObject("id", UUID.class), result.getString("row_label"),
                    result.getInt("seat_number"), result.getString("seat_type"), result.getString("status")),
                    header.id());
            bookings.add(new BookingResponse(header.id(), header.status(),
                    new BookingResponse.ShowtimeSummary(header.showtimeId(), header.movieTitle(),
                            header.startsAt(), header.theatreName(), header.screenName()),
                    seats, header.totalAmountPaise(), "INR", header.createdAt()));
        }
        return bookings;
    }

    private record BookingHeader(UUID id, String status, long totalAmountPaise, OffsetDateTime createdAt,
                                 UUID showtimeId, OffsetDateTime startsAt, String movieTitle,
                                 String theatreName, String screenName) {}
}
