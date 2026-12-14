package com.movieticket.showtimes;

import java.util.UUID;

public record SeatRecord(UUID id, String row, int number, String type, String status) {}
