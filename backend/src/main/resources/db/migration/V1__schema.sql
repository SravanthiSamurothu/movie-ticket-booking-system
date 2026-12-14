CREATE TABLE users (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(320) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE movies (
    id UUID PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    overview TEXT NOT NULL,
    duration_minutes INTEGER NOT NULL CHECK (duration_minutes > 0),
    language VARCHAR(80) NOT NULL,
    rating VARCHAR(20) NOT NULL,
    poster_url TEXT,
    release_date DATE NOT NULL
);

CREATE TABLE theatres (
    id UUID PRIMARY KEY,
    name VARCHAR(160) NOT NULL,
    city VARCHAR(120) NOT NULL
);

CREATE TABLE screens (
    id UUID PRIMARY KEY,
    theatre_id UUID NOT NULL REFERENCES theatres(id),
    name VARCHAR(80) NOT NULL,
    UNIQUE (theatre_id, name)
);

CREATE TABLE seats (
    id UUID PRIMARY KEY,
    screen_id UUID NOT NULL REFERENCES screens(id),
    row_label VARCHAR(4) NOT NULL,
    seat_number INTEGER NOT NULL CHECK (seat_number > 0),
    seat_type VARCHAR(30) NOT NULL,
    UNIQUE (screen_id, row_label, seat_number)
);

CREATE TABLE showtimes (
    id UUID PRIMARY KEY,
    movie_id UUID NOT NULL REFERENCES movies(id),
    screen_id UUID NOT NULL REFERENCES screens(id),
    starts_at TIMESTAMPTZ NOT NULL,
    price_per_seat_paise INTEGER NOT NULL CHECK (price_per_seat_paise > 0)
);

CREATE TABLE bookings (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id),
    showtime_id UUID NOT NULL REFERENCES showtimes(id),
    status VARCHAR(20) NOT NULL CHECK (status IN ('CONFIRMED')),
    total_amount_paise BIGINT NOT NULL CHECK (total_amount_paise > 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE booking_seats (
    id UUID PRIMARY KEY,
    booking_id UUID NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
    showtime_id UUID NOT NULL REFERENCES showtimes(id),
    seat_id UUID NOT NULL REFERENCES seats(id),
    price_paise INTEGER NOT NULL CHECK (price_paise > 0),
    UNIQUE (showtime_id, seat_id)
);

CREATE INDEX idx_showtimes_movie_starts_at ON showtimes(movie_id, starts_at);
CREATE INDEX idx_bookings_user_created_at ON bookings(user_id, created_at DESC);
