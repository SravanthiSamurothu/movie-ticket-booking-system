# REST API

Base path: `/api/v1`. Successful responses are JSON. Errors use:

```json
{ "error": { "code": "VALIDATION_FAILED", "message": "..." } }
```

## Authentication

- `POST /auth/register` — `{ "name", "email", "password" }`; returns `{ "token", "tokenType": "Bearer", "user": { "id", "name", "email", "role": "customer" } }`.
- `POST /auth/login` — `{ "email", "password" }`; returns the same shape.
- `GET /auth/me` — requires `Authorization: Bearer <token>`; returns the public user.

Passwords are BCrypt-hashed. JWTs expire after 24 hours.

## Movies and showtimes

- `GET /movies` — `{ "items": [movie] }`
- `GET /movies/{id}` — `movie`
- `GET /movies/{movieId}/showtimes?date=YYYY-MM-DD` — `{ "items": [showtime] }`; `date` is optional and interpreted in Asia/Kolkata.
- `GET /showtimes/{showtimeId}/seats` — `{ "seats": [seat] }`

Movie fields: `id`, `title`, `overview`, `durationMinutes`, `language`, `rating`, `posterUrl`, and `releaseDate`.

Showtime fields: `id`, `movieId`, `startsAt`, `pricePerSeatPaise`, `theatreName`, `city`, `screenName`, and `availableSeats`. Seat fields: `id`, `row`, `number`, `type`, and `status` (`available` or `booked`).

## Bookings

- `POST /bookings` — requires authentication; accepts `{ "showtimeId": "<uuid>", "seatIds": ["<uuid>"] }`; returns the confirmed booking.
- `GET /bookings/me` — requires authentication; returns `{ "items": [booking] }`.

The customer ID is taken from the JWT, never from the request. The server calculates the price. A unique database constraint on `(showtime_id, seat_id)` prevents duplicate seat bookings, including concurrent requests. Conflicting bookings return `409`. Payment is simulated; no card information is collected.
