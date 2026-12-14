package com.movieticket.showtimes;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ShowtimeRepository {
    private static final RowMapper<ShowtimeRecord> SHOWTIME_MAPPER = (result, rowNumber) ->
            new ShowtimeRecord(result.getObject("id", UUID.class), result.getObject("movie_id", UUID.class),
                    result.getObject("starts_at", OffsetDateTime.class), result.getInt("price_per_seat_paise"),
                    result.getString("theatre_name"), result.getString("city"), result.getString("screen_name"),
                    result.getInt("available_seats"));

    private final JdbcTemplate jdbc;

    public ShowtimeRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<ShowtimeRecord> findByMovie(UUID movieId, LocalDate date) {
        String sql = """
                SELECT st.id, st.movie_id, st.starts_at, st.price_per_seat_paise,
                       t.name AS theatre_name, t.city, sc.name AS screen_name,
                       (SELECT count(*) FROM seats s WHERE s.screen_id = st.screen_id)
                       - (SELECT count(*) FROM booking_seats bs WHERE bs.showtime_id = st.id) AS available_seats
                FROM showtimes st
                JOIN screens sc ON sc.id = st.screen_id
                JOIN theatres t ON t.id = sc.theatre_id
                WHERE st.movie_id = ?
                """ + (date == null ? "" : " AND st.starts_at >= ? AND st.starts_at < ? ")
                + " ORDER BY st.starts_at";
        if (date == null) {
            return jdbc.query(sql, SHOWTIME_MAPPER, movieId);
        }
        OffsetDateTime from = date.atStartOfDay(ZoneId.of("Asia/Kolkata")).toOffsetDateTime();
        return jdbc.query(sql, SHOWTIME_MAPPER, movieId, from, from.plusDays(1));
    }

    public Optional<ShowtimeRecord> findById(UUID showtimeId) {
        return jdbc.query("""
                SELECT st.id, st.movie_id, st.starts_at, st.price_per_seat_paise,
                       t.name AS theatre_name, t.city, sc.name AS screen_name,
                       (SELECT count(*) FROM seats s WHERE s.screen_id = st.screen_id)
                       - (SELECT count(*) FROM booking_seats bs WHERE bs.showtime_id = st.id) AS available_seats
                FROM showtimes st
                JOIN screens sc ON sc.id = st.screen_id
                JOIN theatres t ON t.id = sc.theatre_id
                WHERE st.id = ?
                """, SHOWTIME_MAPPER, showtimeId).stream().findFirst();
    }

    public List<SeatRecord> findSeats(UUID showtimeId) {
        return jdbc.query("""
                SELECT s.id, s.row_label, s.seat_number, s.seat_type,
                       CASE WHEN bs.id IS NULL THEN 'available' ELSE 'booked' END AS status
                FROM showtimes st
                JOIN seats s ON s.screen_id = st.screen_id
                LEFT JOIN booking_seats bs ON bs.showtime_id = st.id AND bs.seat_id = s.id
                WHERE st.id = ?
                ORDER BY s.row_label, s.seat_number
                """, (result, rowNumber) -> new SeatRecord(
                result.getObject("id", UUID.class), result.getString("row_label"),
                result.getInt("seat_number"), result.getString("seat_type"), result.getString("status")),
                showtimeId);
    }
}
