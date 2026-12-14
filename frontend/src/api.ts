export type User = {
  id: string;
  name: string;
  email: string;
  role: string;
};

export type AuthResult = {
  token: string;
  tokenType: string;
  user: User;
};

export type Movie = {
  id: string;
  title: string;
  overview: string;
  durationMinutes: number;
  language: string;
  rating: string;
  posterUrl: string | null;
  releaseDate: string;
};

export type Showtime = {
  id: string;
  movieId: string;
  startsAt: string;
  pricePerSeatPaise: number;
  theatreName: string;
  city: string;
  screenName: string;
  availableSeats: number;
};

export type Seat = {
  id: string;
  row: string;
  number: number;
  type: string;
  status: "available" | "booked";
};

export type Booking = {
  id: string;
  status: string;
  showtime: {
    id: string;
    movieTitle: string;
    startsAt: string;
    theatreName: string;
    screenName: string;
  };
  seats: Seat[];
  totalAmountPaise: number;
  currency: string;
  createdAt: string;
};

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? "/api/v1";
const TOKEN_KEY = "movie-ticket-token";

export function getToken() {
  return localStorage.getItem(TOKEN_KEY);
}

export function saveToken(token: string | null) {
  if (token) localStorage.setItem(TOKEN_KEY, token);
  else localStorage.removeItem(TOKEN_KEY);
}

async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const headers = new Headers(init.headers);
  if (init.body) headers.set("Content-Type", "application/json");
  const token = getToken();
  if (token) headers.set("Authorization", `Bearer ${token}`);

  const response = await fetch(`${API_BASE}${path}`, { ...init, headers });
  const body: unknown = await response.json().catch(() => null);
  if (!response.ok) {
    const message =
      typeof body === "object" &&
      body !== null &&
      "error" in body &&
      typeof body.error === "object" &&
      body.error !== null &&
      "message" in body.error
        ? String(body.error.message)
        : "The request could not be completed.";
    throw new Error(message);
  }
  return body as T;
}

export const api = {
  movies: () => request<{ items: Movie[] }>("/movies"),
  showtimes: (movieId: string) =>
    request<{ items: Showtime[] }>(`/movies/${movieId}/showtimes`),
  seats: (showtimeId: string) =>
    request<{ seats: Seat[] }>(`/showtimes/${showtimeId}/seats`),
  register: (name: string, email: string, password: string) =>
    request<AuthResult>("/auth/register", {
      method: "POST",
      body: JSON.stringify({ name, email, password }),
    }),
  login: (email: string, password: string) =>
    request<AuthResult>("/auth/login", {
      method: "POST",
      body: JSON.stringify({ email, password }),
    }),
  me: () => request<User>("/auth/me"),
  bookings: () => request<{ items: Booking[] }>("/bookings/me"),
  book: (showtimeId: string, seatIds: string[]) =>
    request<Booking>("/bookings", {
      method: "POST",
      body: JSON.stringify({ showtimeId, seatIds }),
    }),
};
