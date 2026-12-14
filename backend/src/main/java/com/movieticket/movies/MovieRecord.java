package com.movieticket.movies;

import java.time.LocalDate;
import java.util.UUID;

public record MovieRecord(UUID id, String title, String overview, int durationMinutes,
                          String language, String rating, String posterUrl, LocalDate releaseDate) {}
