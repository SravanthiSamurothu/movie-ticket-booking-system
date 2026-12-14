package com.movieticket.showtimes;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ShowtimeRecord(UUID id, UUID movieId, OffsetDateTime startsAt,
                             int pricePerSeatPaise, String theatreName, String city,
                             String screenName, int availableSeats) {}
