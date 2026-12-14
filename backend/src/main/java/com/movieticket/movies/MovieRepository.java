package com.movieticket.movies;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class MovieRepository {
    private static final RowMapper<MovieRecord> MOVIE_MAPPER = (result, rowNumber) ->
            new MovieRecord(result.getObject("id", UUID.class), result.getString("title"),
                    result.getString("overview"), result.getInt("duration_minutes"),
                    result.getString("language"), result.getString("rating"),
                    result.getString("poster_url"), result.getObject("release_date", java.time.LocalDate.class));

    private final JdbcTemplate jdbc;

    public MovieRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<MovieRecord> findAll() {
        return jdbc.query("""
                SELECT id, title, overview, duration_minutes, language, rating, poster_url, release_date
                FROM movies ORDER BY release_date DESC, title
                """, MOVIE_MAPPER);
    }

    public Optional<MovieRecord> findById(UUID id) {
        return jdbc.query("""
                SELECT id, title, overview, duration_minutes, language, rating, poster_url, release_date
                FROM movies WHERE id = ?
                """, MOVIE_MAPPER, id).stream().findFirst();
    }
}
