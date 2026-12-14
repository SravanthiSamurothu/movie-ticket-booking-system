package com.movieticket.showtimes;

import com.movieticket.movies.MovieRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class ShowtimeController {
    private final MovieRepository movies;
    private final ShowtimeRepository showtimes;

    public ShowtimeController(MovieRepository movies, ShowtimeRepository showtimes) {
        this.movies = movies;
        this.showtimes = showtimes;
    }

    @GetMapping("/movies/{movieId}/showtimes")
    public ShowtimeList listForMovie(@PathVariable UUID movieId, @RequestParam(required = false) LocalDate date) {
        if (movies.findById(movieId).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Movie not found.");
        }
        return new ShowtimeList(showtimes.findByMovie(movieId, date));
    }

    @GetMapping("/showtimes/{showtimeId}/seats")
    public SeatList seats(@PathVariable UUID showtimeId) {
        if (showtimes.findById(showtimeId).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Showtime not found.");
        }
        return new SeatList(showtimes.findSeats(showtimeId));
    }

    public record ShowtimeList(List<ShowtimeRecord> items) {}
    public record SeatList(List<SeatRecord> seats) {}
}
