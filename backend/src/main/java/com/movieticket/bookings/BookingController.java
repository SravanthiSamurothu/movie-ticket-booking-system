package com.movieticket.bookings;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {
    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse create(@AuthenticationPrincipal String email,
                                  @Valid @RequestBody CreateBookingRequest request) {
        return bookingService.create(email, request.showtimeId(), request.seatIds());
    }

    @GetMapping("/me")
    public BookingResponse.BookingList mine(@AuthenticationPrincipal String email) {
        return new BookingResponse.BookingList(bookingService.findForUser(email));
    }

    public record CreateBookingRequest(@NotNull UUID showtimeId, @NotEmpty List<@NotNull UUID> seatIds) {}
}
