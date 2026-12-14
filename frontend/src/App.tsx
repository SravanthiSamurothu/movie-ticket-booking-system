import { FormEvent, useCallback, useEffect, useMemo, useState } from "react";
import { api, Booking, getToken, Movie, saveToken, Seat, Showtime, User } from "./api";

function formatTime(value: string) {
  return new Intl.DateTimeFormat("en-IN", {
    weekday: "short",
    day: "numeric",
    month: "short",
    hour: "numeric",
    minute: "2-digit",
  }).format(new Date(value));
}

function formatMoney(paise: number) {
  return new Intl.NumberFormat("en-IN", {
    style: "currency",
    currency: "INR",
    maximumFractionDigits: 0,
  }).format(paise / 100);
}

export default function App() {
  const [movies, setMovies] = useState<Movie[]>([]);
  const [selectedMovie, setSelectedMovie] = useState<Movie | null>(null);
  const [showtimes, setShowtimes] = useState<Showtime[]>([]);
  const [selectedShowtime, setSelectedShowtime] = useState<Showtime | null>(null);
  const [seats, setSeats] = useState<Seat[]>([]);
  const [selectedSeatIds, setSelectedSeatIds] = useState<string[]>([]);
  const [user, setUser] = useState<User | null>(null);
  const [authOpen, setAuthOpen] = useState(false);
  const [registerMode, setRegisterMode] = useState(false);
  const [bookings, setBookings] = useState<Booking[]>([]);
  const [showBookings, setShowBookings] = useState(false);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  const refreshMovies = useCallback(async () => {
    const result = await api.movies();
    setMovies(result.items);
  }, []);

  useEffect(() => {
    refreshMovies().catch((reason: unknown) =>
      setError(reason instanceof Error ? reason.message : "Could not load movies."),
    );
    if (getToken()) {
      api.me()
        .then(setUser)
        .catch(() => {
          saveToken(null);
          setUser(null);
        });
    }
  }, [refreshMovies]);

  async function selectMovie(movie: Movie) {
    setError("");
    setNotice("");
    setSelectedMovie(movie);
    setSelectedShowtime(null);
    setSeats([]);
    setSelectedSeatIds([]);
    setShowBookings(false);
    setBusy(true);
    try {
      const result = await api.showtimes(movie.id);
      setShowtimes(result.items);
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "Could not load showtimes.");
      setShowtimes([]);
    } finally {
      setBusy(false);
    }
  }

  async function selectShowtime(showtime: Showtime) {
    setError("");
    setSelectedShowtime(showtime);
    setSelectedSeatIds([]);
    setBusy(true);
    try {
      const result = await api.seats(showtime.id);
      setSeats(result.seats);
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "Could not load seats.");
      setSeats([]);
    } finally {
      setBusy(false);
    }
  }

  function toggleSeat(seat: Seat) {
    if (seat.status !== "available") return;
    setSelectedSeatIds((current) =>
      current.includes(seat.id)
        ? current.filter((id) => id !== seat.id)
        : [...current, seat.id],
    );
  }

  async function submitBooking() {
    if (!selectedShowtime || selectedSeatIds.length === 0) return;
    if (!user) {
      setAuthOpen(true);
      setNotice("Sign in to complete your booking.");
      return;
    }
    setBusy(true);
    setError("");
    try {
      const booking = await api.book(selectedShowtime.id, selectedSeatIds);
      setNotice(`Booking confirmed. Your reference is ${booking.id.slice(0, 8).toUpperCase()}.`);
      setSelectedSeatIds([]);
      await selectShowtime(selectedShowtime);
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "Could not complete booking.");
      await selectShowtime(selectedShowtime);
    } finally {
      setBusy(false);
    }
  }

  async function openBookings() {
    if (!user) {
      setAuthOpen(true);
      return;
    }
    setError("");
    setSelectedMovie(null);
    setSelectedShowtime(null);
    setShowBookings(true);
    setBusy(true);
    try {
      const result = await api.bookings();
      setBookings(result.items);
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "Could not load bookings.");
    } finally {
      setBusy(false);
    }
  }

  function signOut() {
    saveToken(null);
    setUser(null);
    setBookings([]);
    setShowBookings(false);
    setNotice("You have signed out.");
  }

  function handleAuthenticated(result: { token: string; user: User }) {
    saveToken(result.token);
    setUser(result.user);
    setAuthOpen(false);
    setNotice(`Welcome${result.user.name ? `, ${result.user.name}` : ""}.`);
    setError("");
  }

  const totalPaise = useMemo(
    () => (selectedShowtime?.pricePerSeatPaise ?? 0) * selectedSeatIds.length,
    [selectedShowtime, selectedSeatIds.length],
  );
  const seatsByRow = useMemo(() => {
    const rows = new Map<string, Seat[]>();
    for (const seat of seats) rows.set(seat.row, [...(rows.get(seat.row) ?? []), seat]);
    return [...rows.entries()];
  }, [seats]);

  return (
    <div className="app-shell">
      <header className="topbar">
        <button className="brand" onClick={() => { setSelectedMovie(null); setShowBookings(false); }}>
          <span className="brand-mark">R</span>
          <span>reel<span className="brand-light">time</span></span>
        </button>
        <nav className="top-actions">
          <button className={`nav-link ${!showBookings ? "active" : ""}`} onClick={() => {
            setShowBookings(false);
            setSelectedMovie(null);
          }}>Movies</button>
          <button className={`nav-link ${showBookings ? "active" : ""}`} onClick={openBookings}>My bookings</button>
          {user ? (
            <div className="account">
              <span className="user-name">{user.name}</span>
              <button className="outline-button" onClick={signOut}>Sign out</button>
            </div>
          ) : (
            <button className="primary-button compact" onClick={() => { setRegisterMode(false); setAuthOpen(true); }}>Sign in</button>
          )}
        </nav>
      </header>

      <main>
        <section className="hero">
          <div className="hero-copy">
            <p className="eyebrow"><span className="live-dot" /> YOUR NEXT GREAT NIGHT OUT</p>
            <h1>Stories are better<br />on the <em>big screen.</em></h1>
            <p className="hero-description">Find your film. Pick your seats. Make it a night to remember.</p>
            <a className="hero-cta" href="#now-showing">Explore movies <span>↓</span></a>
          </div>
          <div className="hero-art" aria-hidden="true">
            <div className="orbit orbit-one" />
            <div className="orbit orbit-two" />
            <div className="ticket-art"><span>ADMIT ONE</span><strong>✦</strong><small>TONIGHT</small></div>
            <div className="hero-star star-one">✦</div>
            <div className="hero-star star-two">✦</div>
          </div>
          <div className="hero-bottom"><span>CURATED FOR YOUR EVENING</span><span>SCROLL TO DISCOVER&nbsp; ↓</span></div>
        </section>

        <section className="content-section" id="now-showing">
          <div className="section-heading">
            <div>
              <p className="eyebrow">THE BIG SCREEN, YOUR WAY</p>
              <h2>{showBookings ? "Your bookings" : "Now showing"}<span className="heading-period">.</span></h2>
            </div>
            {!showBookings && <span className="section-count">{movies.length} FILMS TO EXPLORE</span>}
          </div>

          {error && <div className="notice error-notice" role="alert">{error}</div>}
          {notice && <div className="notice success-notice" role="status">{notice}</div>}

          {showBookings ? (
            <div className="booking-list">
              {busy && <p className="muted">Loading your bookings…</p>}
              {!busy && bookings.length === 0 && <div className="empty-state"><span>✦</span><h3>No bookings yet</h3><p>Your next movie night is waiting.</p><button className="primary-button" onClick={() => { setShowBookings(false); setSelectedMovie(null); }}>Browse movies</button></div>}
              {bookings.map((booking) => (
                <article className="booking-card" key={booking.id}>
                  <div className="booking-date"><span>SHOWTIME</span><strong>{formatTime(booking.showtime.startsAt)}</strong></div>
                  <div className="booking-info"><h3>{booking.showtime.movieTitle}</h3><p>{booking.showtime.theatreName} · {booking.showtime.screenName}</p><p>Seats: {booking.seats.map((seat) => `${seat.row}${seat.number}`).join(", ")}</p></div>
                  <div className="booking-price"><span>{booking.status}</span><strong>{formatMoney(booking.totalAmountPaise)}</strong></div>
                </article>
              ))}
            </div>
          ) : (
            <div className="movie-grid">
              {movies.map((movie, index) => (
                <article className="movie-card" key={movie.id}>
                  <button className={`poster poster-${index % 4}`} onClick={() => selectMovie(movie)} aria-label={`View showtimes for ${movie.title}`}>
                    {movie.posterUrl ? <img src={movie.posterUrl} alt="" /> : <span className="poster-symbol">{["◈", "✳", "◉", "✦"][index % 4]}</span>}
                    <span className="poster-rating">{movie.rating}</span>
                    <span className="poster-action">VIEW FILM&nbsp; ↗</span>
                  </button>
                  <div className="movie-meta"><span>{movie.language.toUpperCase()}</span><span>{movie.durationMinutes} MIN</span></div>
                  <h3>{movie.title}</h3>
                  <p className="movie-overview">{movie.overview}</p>
                  <button className="text-button" onClick={() => selectMovie(movie)}>Find showtimes <span>→</span></button>
                </article>
              ))}
              {movies.length === 0 && !error && <p className="muted">Loading films…</p>}
            </div>
          )}
        </section>

        {selectedMovie && !showBookings && (
          <section className="selection-panel">
            <div className="selection-heading">
              <div><p className="eyebrow">PICK YOUR SCREENING</p><h2>{selectedMovie.title}<span className="heading-period">.</span></h2></div>
              <button className="close-button" onClick={() => { setSelectedMovie(null); setSelectedShowtime(null); }}>×</button>
            </div>
            {busy && !selectedShowtime && <p className="muted">Finding showtimes…</p>}
            {!busy && showtimes.length === 0 && <p className="muted">There are no upcoming showtimes for this movie yet.</p>}
            <div className="showtime-grid">
              {showtimes.map((showtime) => (
                <button className={`showtime-card ${selectedShowtime?.id === showtime.id ? "selected" : ""}`} key={showtime.id} onClick={() => selectShowtime(showtime)}>
                  <strong>{formatTime(showtime.startsAt)}</strong><span>{showtime.theatreName} · {showtime.city}</span><small>{showtime.availableSeats} seats · {formatMoney(showtime.pricePerSeatPaise)}</small>
                </button>
              ))}
            </div>
            {selectedShowtime && (
              <div className="seat-picker">
                <div className="screen-indicator"><span>SCREEN</span></div>
                <div className="seat-legend"><span><i className="legend-seat available-seat" /> Available</span><span><i className="legend-seat chosen-seat" /> Selected</span><span><i className="legend-seat booked-seat" /> Booked</span></div>
                <div className="seat-map">
                  {seatsByRow.map(([row, rowSeats]) => (
                    <div className="seat-row" key={row}><span className="row-label">{row}</span>
                      {rowSeats.map((seat) => {
                        const selected = selectedSeatIds.includes(seat.id);
                        return <button key={seat.id} disabled={seat.status === "booked"} onClick={() => toggleSeat(seat)} title={`${row}${seat.number} · ${seat.type}`} className={`seat ${seat.status === "booked" ? "booked-seat" : selected ? "chosen-seat" : "available-seat"}`}>{seat.number}</button>;
                      })}
                      <span className="row-label">{row}</span>
                    </div>
                  ))}
                </div>
                <div className="booking-action">
                  <div><span>{selectedSeatIds.length} seat{selectedSeatIds.length === 1 ? "" : "s"} selected</span><strong>{formatMoney(totalPaise)}</strong></div>
                  <button className="primary-button" disabled={selectedSeatIds.length === 0 || busy} onClick={submitBooking}>{busy ? "Please wait…" : user ? "Confirm booking" : "Sign in to book"} <span>→</span></button>
                </div>
              </div>
            )}
          </section>
        )}
      </main>
      <footer><span>© 2026 REELTIME CINEMAS</span><span>MADE FOR MOVIE PEOPLE&nbsp; ✦</span></footer>

      {authOpen && <AuthDialog registerMode={registerMode} setRegisterMode={setRegisterMode} onClose={() => setAuthOpen(false)} onAuthenticated={handleAuthenticated} />}
    </div>
  );
}

type AuthDialogProps = {
  registerMode: boolean;
  setRegisterMode: (value: boolean) => void;
  onClose: () => void;
  onAuthenticated: (result: { token: string; user: User }) => void;
};

function AuthDialog({ registerMode, setRegisterMode, onClose, onAuthenticated }: AuthDialogProps) {
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError("");
    setBusy(true);
    try {
      const result = registerMode
        ? await api.register(name, email, password)
        : await api.login(email, password);
      onAuthenticated(result);
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "Could not sign in.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="modal-backdrop" role="presentation" onMouseDown={(event) => { if (event.target === event.currentTarget) onClose(); }}>
      <section className="auth-modal" role="dialog" aria-modal="true" aria-labelledby="auth-title">
        <button className="close-button modal-close" onClick={onClose} aria-label="Close">×</button>
        <p className="eyebrow">YOUR NEXT MOVIE NIGHT</p>
        <h2 id="auth-title">{registerMode ? "Join the show" : "Welcome back"}<span className="heading-period">.</span></h2>
        <p className="muted">{registerMode ? "Create an account to reserve your seats." : "Sign in to pick up where you left off."}</p>
        <form onSubmit={submit} className="auth-form">
          {registerMode && <label>Your name<input autoComplete="name" value={name} onChange={(event) => setName(event.target.value)} required maxLength={120} /></label>}
          <label>Email address<input type="email" autoComplete="email" value={email} onChange={(event) => setEmail(event.target.value)} required maxLength={320} /></label>
          <label>Password<input type="password" autoComplete={registerMode ? "new-password" : "current-password"} value={password} onChange={(event) => setPassword(event.target.value)} required minLength={8} maxLength={72} /></label>
          {error && <p className="form-error" role="alert">{error}</p>}
          <button className="primary-button full-width" disabled={busy}>{busy ? "Please wait…" : registerMode ? "Create account" : "Sign in"} <span>→</span></button>
        </form>
        <p className="auth-switch">{registerMode ? "Already have an account?" : "New to ReelTime?"} <button onClick={() => { setError(""); setRegisterMode(!registerMode); }}>{registerMode ? "Sign in" : "Create account"}</button></p>
      </section>
    </div>
  );
}
