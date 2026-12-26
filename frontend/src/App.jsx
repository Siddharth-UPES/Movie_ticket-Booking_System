import { useEffect, useMemo, useState } from "react";
import {
  Link, NavLink, Navigate, Outlet, Route, Routes, useLocation, useNavigate, useParams,
} from "react-router-dom";

const SELECTION_KEY = "grand-lumiere-selection";

async function api(path, options = {}) {
  const response = await fetch(path, {
    credentials: "same-origin",
    ...options,
    headers: { ...(options.body ? { "Content-Type": "application/json" } : {}), ...options.headers },
  });
  const body = response.status === 204 ? null : await response.json().catch(() => null);
  if (!response.ok) throw new Error(body?.error || "Request failed (" + response.status + ")");
  return body;
}

const money = (value) => new Intl.NumberFormat("en-IN", {
  style: "currency", currency: "INR", maximumFractionDigits: 0,
}).format(Number(value || 0));

const time = (value) => new Date(value).toLocaleString("en-IN", {
  weekday: "short", day: "numeric", month: "short", hour: "numeric", minute: "2-digit",
});

function App() {
  const [user, setUser] = useState(null);
  const [checking, setChecking] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    let active = true;
    api("/api/auth/me").then((customer) => active && setUser(customer))
      .catch(() => active && setUser(null))
      .finally(() => active && setChecking(false));
    return () => { active = false; };
  }, []);

  async function login(email, password) {
    const customer = await api("/api/auth/login", {
      method: "POST", body: JSON.stringify({ email, password }),
    });
    setUser(customer);
    navigate("/now-playing");
  }

  async function register(name, email, password, mobileNumber) {
    const customer = await api("/api/auth/register", {
      method: "POST",
      body: JSON.stringify({ name, email, password, mobileNumber }),
    });
    setUser(customer);
    navigate("/now-playing");
  }

  async function logout() {
    try { await api("/api/auth/logout", { method: "POST" }); }
    finally { setUser(null); navigate("/login"); }
  }

  if (checking) return <Loading label="Opening Velvet Screen" />;
  return <Routes>
    <Route path="/login" element={user ? <Navigate to="/now-playing" replace /> : <LoginPage onLogin={login} onRegister={register} />} />
    <Route element={user ? <Layout user={user} onLogout={logout} /> : <Navigate to="/login" replace />}>
      <Route path="/" element={<Navigate to="/now-playing" replace />} />
      <Route path="/now-playing" element={<CatalogPage />} />
      <Route path="/movies" element={<CatalogPage directory />} />
      <Route path="/movies/:movieId" element={<MoviePage />} />
      <Route path="/screenings/:screeningId/seats" element={<SeatsPage />} />
      <Route path="/checkout" element={<CheckoutPage user={user} />} />
      <Route path="/confirmation/:bookingCode" element={<ConfirmationPage />} />
      <Route path="/my-tickets" element={<TicketsPage />} />
      <Route path="*" element={<Navigate to="/now-playing" replace />} />
    </Route>
  </Routes>;
}

function Layout({ user, onLogout }) {
  const [menuOpen, setMenuOpen] = useState(false);
  const location = useLocation();
  useEffect(() => setMenuOpen(false), [location.pathname]);
  const pageName = location.pathname.startsWith("/my-tickets") ? "My tickets"
    : location.pathname.startsWith("/movies") ? "Movie library"
      : location.pathname.startsWith("/screenings") ? "Choose your seats"
        : location.pathname.startsWith("/checkout") ? "Checkout"
          : location.pathname.startsWith("/confirmation") ? "Booking confirmed"
            : "Now showing";

  return <div className="dashboard-shell">
    {menuOpen && <button className="sidebar-scrim" aria-label="Close navigation" onClick={() => setMenuOpen(false)} />}
    <aside className={"sidebar" + (menuOpen ? " sidebar-open" : "")}>
      <Link className="sidebar-brand" to="/now-playing"><span className="sidebar-mark">V</span><span>VELVET <b>SCREEN</b><small>PRIVATE CINEMA CLUB</small></span></Link>
      <div className="sidebar-overline">YOUR SPACE</div>
      <div className="sidebar-profile"><span className="profile-avatar">{user.name?.charAt(0).toUpperCase()}</span><span><b>{user.name}</b><small>Velvet member</small></span><i /></div>
      <div className="sidebar-overline sidebar-nav-title">DISCOVER</div>
      <nav className="sidebar-nav" aria-label="Main navigation">
        <NavLink to="/now-playing" className={({ isActive }) => "sidebar-link" + (isActive ? " active" : "")}><span className="sidebar-icon">◈</span><span>Now showing</span><span className="nav-arrow">›</span></NavLink>
        <NavLink to="/movies" className={({ isActive }) => "sidebar-link" + (isActive ? " active" : "")}><span className="sidebar-icon">▤</span><span>Movie collection</span><span className="nav-arrow">›</span></NavLink>
      </nav>
      <div className="sidebar-overline sidebar-nav-title">YOUR ACCOUNT</div>
      <nav className="sidebar-nav" aria-label="Account navigation">
        <NavLink to="/my-tickets" className={({ isActive }) => "sidebar-link" + (isActive ? " active" : "")}><span className="sidebar-icon">▣</span><span>My tickets</span><span className="nav-arrow">›</span></NavLink>
      </nav>
      <div className="sidebar-promo"><span className="promo-star">✦</span><small>THE EVENING EDIT</small><b>Make tonight<br />a little special.</b><Link to="/movies">Find your film <span>→</span></Link></div>
      <div className="sidebar-bottom"><button className="sidebar-logout" onClick={onLogout}><span>↗</span> Sign out</button><small>VELVET SCREEN · EST. 2026</small></div>
    </aside>
    <div className="workspace">
      <header className="workspace-topbar"><div className="workspace-heading"><button className="menu-toggle" aria-label="Open navigation" aria-expanded={menuOpen} onClick={() => setMenuOpen(true)}>☰</button><div><small>VELVET SCREEN <span>/</span> MEMBER SPACE</small><b>{pageName}</b></div></div><div className="workspace-user"><span className="workspace-avatar">{user.name?.charAt(0).toUpperCase()}</span><div><b>{user.name}</b><small>Member account</small></div></div></header>
      <main className="workspace-main"><Outlet /></main>
      <footer className="workspace-footer"><span>VELVET SCREEN</span><span>Good films. Good company.</span></footer>
    </div>
  </div>;
}

function LoginPage({ onLogin, onRegister }) {
  const [mode, setMode] = useState("login");
  const [name, setName] = useState("");
  const [mobileNumber, setMobileNumber] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  async function submit(event) {
    event.preventDefault(); setBusy(true); setError("");
    if (mode === "register" && password !== confirmPassword) {
      setError("Your passwords do not match."); setBusy(false); return;
    }
    try {
      if (mode === "register") await onRegister(name, email, password, mobileNumber);
      else await onLogin(email, password);
    }
    catch (problem) { setError(problem.message); }
    finally { setBusy(false); }
  }
  return <main className="login-layout">
    <section className="login-story">
      <Link className="brand light" to="/login"><span className="brand-mark">V</span><span>VELVET <b>SCREEN</b></span></Link>
      <div><p className="eyebrow">A more considered kind of cinema</p><h1>Your next<br /><em>great night</em><br />starts here.</h1><p>Choose a story, settle into your seat, and let the evening take its time.</p></div>
      <small>✦ &nbsp;A little more cinema. A lot more atmosphere.</small>
    </section>
    <section className="login-panel"><div className="login-card">
      <p className="eyebrow">Your private cinema, made personal</p><h2>{mode === "login" ? "Welcome back." : "Join the club."}</h2><p className="muted">{mode === "login" ? "Sign in to continue to your next great film." : "Create your Velvet Screen membership."}</p>
      <div className="auth-switch" role="tablist" aria-label="Account access"><button type="button" role="tab" aria-selected={mode === "login"} className={mode === "login" ? "chosen" : ""} onClick={() => { setMode("login"); setError(""); }}>Sign in</button><button type="button" role="tab" aria-selected={mode === "register"} className={mode === "register" ? "chosen" : ""} onClick={() => { setMode("register"); setError(""); }}>Create account</button></div>
      <form className="form" onSubmit={submit}>
        {mode === "register" && <label>Full name<input autoComplete="name" required maxLength="80" value={name} onChange={(event) => setName(event.target.value)} placeholder="Your name" /></label>}
        <label>Email address<input type="email" autoComplete="username" required value={email} onChange={(event) => setEmail(event.target.value)} placeholder="you@example.com" /></label>
        {mode === "register" && <label>Mobile number<input type="tel" autoComplete="tel" required minLength="8" maxLength="20" value={mobileNumber} onChange={(event) => setMobileNumber(event.target.value)} placeholder="+91 98765 43210" /></label>}
        <label>Password<input type="password" autoComplete={mode === "login" ? "current-password" : "new-password"} minLength={mode === "register" ? 8 : undefined} maxLength="72" required value={password} onChange={(event) => setPassword(event.target.value)} placeholder={mode === "login" ? "Enter your password" : "At least 8 characters"} /></label>
        {mode === "register" && <label>Confirm password<input type="password" autoComplete="new-password" minLength="8" maxLength="72" required value={confirmPassword} onChange={(event) => setConfirmPassword(event.target.value)} placeholder="Enter your password again" /></label>}
        {error && <p className="error" role="alert">{error}</p>}
        <button className="button primary wide" disabled={busy}>{busy ? "Please wait…" : mode === "login" ? "Sign in →" : "Create my account →"}</button>
      </form>
      {mode === "login" && <div className="demo"><b>Try the demo account</b><span>demo@grandlumiere.com</span><span>movie123</span></div>}
      <p className="auth-footnote">{mode === "login" ? <>New to Velvet Screen? <button type="button" onClick={() => { setMode("register"); setError(""); }}>Create an account</button></> : <>Already a member? <button type="button" onClick={() => { setMode("login"); setError(""); }}>Sign in instead</button></>}</p>
    </div></section>
  </main>;
}

function useMovies() {
  const [movies, setMovies] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);
  useEffect(() => {
    let active = true;
    api("/api/movies").then((data) => active && setMovies(data))
      .catch((problem) => active && setError(problem.message))
      .finally(() => active && setLoading(false));
    return () => { active = false; };
  }, []);
  return { movies, error, loading };
}

function CatalogPage({ directory = false }) {
  const { movies, error, loading } = useMovies();
  const [query, setQuery] = useState("");
  const [language, setLanguage] = useState("All languages");
  const [page, setPage] = useState(0);
  const pageSize = directory ? 4 : 6;
  const languages = ["All languages", ...new Set(movies.map((movie) => movie.language).filter(Boolean))];
  const catalog = directory ? movies : movies.slice(0, 6);
  const visible = catalog.filter((movie) => (movie.title + movie.genre).toLowerCase().includes(query.toLowerCase()) && (language === "All languages" || movie.language === language));
  const pageCount = Math.max(1, Math.ceil(visible.length / pageSize));
  const pageMovies = directory ? visible.slice(page * pageSize, page * pageSize + pageSize) : visible;
  if (loading) return <Loading label="Finding today's movies" />;
  if (error) return <Problem message={error} />;
  return <div className={"wrap catalog-page " + (directory ? "collection-page" : "now-showing-page")}>
    {!directory && <section className="hero"><div><p className="eyebrow">The lights are going down</p><h1>Stories worth<br /><em>stepping into.</em></h1><p>Six handpicked films. One very good evening.</p><a className="button primary" href="#films">Explore movies ↓</a></div><div className="hero-art"><span>VS</span><b>06</b><small>FILMS NOW<br />SHOWING</small></div><div className="hero-foot">VELVET SCREEN <span>GOOD FILMS. GOOD COMPANY.</span> 06 FILMS</div></section>}
    <div className="section-title" id="films"><div><p className="eyebrow">{directory ? "Your complete cinema guide" : "Currently on our screens"}</p><h2>{directory ? "The movie collection" : "Now showing"}</h2></div><span className="pill">{visible.length} {directory ? "of " + movies.length + " films" : "current films"}</span></div>
    <div className="tools"><input aria-label="Search movies" value={query} onChange={(event) => { setQuery(event.target.value); setPage(0); }} placeholder="Search movies or genres" /><select aria-label="Filter by language" value={language} onChange={(event) => { setLanguage(event.target.value); setPage(0); }}>{languages.map((item) => <option key={item}>{item}</option>)}</select></div>
    {pageMovies.length ? <div className="movie-grid">{pageMovies.map((movie) => <MovieCard movie={movie} key={movie.id} />)}</div> : <div className="empty"><h3>No films found</h3><p>Try another title or language.</p></div>}
    {directory && pageCount > 1 && <nav className="catalog-pagination" aria-label="Movie pages"><button disabled={page === 0} onClick={() => setPage((current) => Math.max(0, current - 1))}>← Previous</button><span>PAGE {page + 1} OF {pageCount}</span><button disabled={page >= pageCount - 1} onClick={() => setPage((current) => Math.min(pageCount - 1, current + 1))}>Next →</button></nav>}
  </div>;
}

function MovieCard({ movie }) {
  const screening = movie.screenings?.[0];
  return <article className="movie-card"><Link className="poster" to={"/movies/" + movie.id}><img src={movie.posterUrl} alt={movie.title + " poster"} /><span>★ {movie.rating.toFixed(1)}</span></Link><div className="movie-card-copy"><div><Link to={"/movies/" + movie.id}>{movie.title}</Link><small>{movie.certificate}</small></div><p>{movie.genre} · {movie.language} · {movie.runtimeMinutes} min</p><Link className="text-link" to={screening ? "/screenings/" + screening.id + "/seats" : "/movies/" + movie.id}>Book tickets →</Link></div></article>;
}

function MoviePage() {
  const { movieId } = useParams();
  const { movies, loading, error } = useMovies();
  const movie = movies.find((item) => String(item.id) === movieId);
  if (loading) return <Loading label="Loading film details" />;
  if (error || !movie) return <Problem message={error || "Movie not found."} />;
  return <div className="wrap"><Link className="back" to="/movies">← Back to movies</Link><section className="detail"><img src={movie.posterUrl} alt={movie.title + " poster"} /><div><p className="eyebrow">{movie.language} · {movie.certificate}</p><h1>{movie.title}</h1><p className="meta">★ {movie.rating.toFixed(1)}　·　{movie.runtimeMinutes} min　·　{movie.genre}</p><p className="synopsis">{movie.synopsis}</p><h2>Choose a showtime</h2><div className="showtimes">{movie.screenings.map((screening) => <Link className="showtime" to={"/screenings/" + screening.id + "/seats"} key={screening.id}><span><b>{time(screening.showTime)}</b><small>{screening.hallName} · {screening.format}</small></span><b>from {money(screening.basePrice)} →</b></Link>)}</div></div></section></div>;
}

function SeatsPage() {
  const { screeningId } = useParams();
  const { movies, loading: moviesLoading } = useMovies();
  const screening = movies.flatMap((movie) => movie.screenings.map((item) => ({ ...item, movie }))).find((item) => String(item.id) === screeningId);
  const [seats, setSeats] = useState([]);
  const [selected, setSelected] = useState([]);
  const [alternatives, setAlternatives] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);
  useEffect(() => {
    let active = true;
    api("/api/screenings/" + screeningId + "/seats").then((data) => active && setSeats(data))
      .catch((problem) => active && setError(problem.message)).finally(() => active && setLoading(false));
    return () => { active = false; };
  }, [screeningId]);
  async function choose(seat) {
    setError("");
    if (seat.status === "OCCUPIED") {
      try { setAlternatives(await api("/api/screenings/" + screeningId + "/alternatives?seat=" + encodeURIComponent(seat.code))); }
      catch (problem) { setError(problem.message); }
      return;
    }
    setAlternatives([]);
    setSelected((current) => current.some((item) => item.id === seat.id) ? current.filter((item) => item.id !== seat.id) : [...current, seat]);
  }
  const total = selected.reduce((sum, seat) => sum + Number(seat.price), 0);
  if (loading || moviesLoading) return <Loading label="Preparing the seat map" />;
  if (!screening) return <Problem message={error || "Screening not found."} />;
  return <div className="wrap"><Link className="back" to={"/movies/" + screening.movie.id}>← Back to film</Link><div className="section-title"><div><p className="eyebrow">Choose your place</p><h2>{screening.movie.title}</h2><p className="muted">{time(screening.showTime)} · {screening.hallName} · {screening.format}</p></div><span className="pill">STEP 01 / 03</span></div>{error && <p className="error">{error}</p>}<div className="seat-layout"><section className="seat-panel"><div className="screen-label">SCREEN</div><div className="seat-map">{"ABCDEFGH".split("").map((row) => <div className="seat-row" key={row}><span>{row}</span>{seats.filter((seat) => seat.rowLetter === row).map((seat) => { const active = selected.some((item) => item.id === seat.id); const suggested = alternatives.some((item) => item.seat.id === seat.id); return <button key={seat.id} aria-label={"Seat " + seat.code + ", " + seat.status.toLowerCase()} aria-pressed={active} className={"seat " + seat.tier.toLowerCase() + " " + seat.status.toLowerCase() + (active ? " selected" : "") + (suggested ? " suggested" : "")} onClick={() => choose(seat)}>{seat.colNumber}</button>; })}<span>{row}</span></div>)}</div><div className="legend"><span>□ Available</span><span>■ Selected</span><span>▧ Taken</span></div>{alternatives.length > 0 && <div className="alternatives"><b>Nearby available seats</b>{alternatives.map((item) => <button key={item.seat.id} onClick={() => { setSelected((current) => current.some((seat) => seat.id === item.seat.id) ? current : [...current, item.seat]); setAlternatives([]); }}>{item.seat.code} · {item.matchScore}% match</button>)}</div>}</section><aside className="selection"><p className="eyebrow">Your selection</p><h3>{selected.length} {selected.length === 1 ? "seat" : "seats"}</h3><div className="selected-codes">{selected.length ? selected.map((seat) => seat.code).join(", ") : "Select seats to continue"}</div><p className="sum-line"><span>Tickets</span><b>{money(total)}</b></p><p className="sum-line"><span>Booking fee</span><b>{money(30)}</b></p><p className="sum-line total"><span>Estimated total</span><b>{money(total + 30)}</b></p><button className="button primary wide" disabled={!selected.length} onClick={() => { sessionStorage.setItem(SELECTION_KEY, JSON.stringify({ screeningId: Number(screeningId), seatIds: selected.map((seat) => seat.id) })); window.location.href = "/checkout"; }}>Continue to checkout →</button><small className="muted">Seats confirm after checkout.</small></aside></div></div>;
}

function CheckoutPage({ user }) {
  const selection = useMemo(() => { try { return JSON.parse(sessionStorage.getItem(SELECTION_KEY) || "null"); } catch { return null; } }, []);
  const [seats, setSeats] = useState([]);
  const [payment, setPayment] = useState("UPI");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const navigate = useNavigate();
  useEffect(() => { if (selection?.screeningId) api("/api/screenings/" + selection.screeningId + "/seats").then(setSeats).catch((problem) => setError(problem.message)); }, [selection]);
  if (!selection?.screeningId || !selection.seatIds?.length) return <Navigate to="/now-playing" replace />;
  const chosen = seats.filter((seat) => selection.seatIds.includes(seat.id));
  const subtotal = chosen.reduce((sum, seat) => sum + Number(seat.price), 0);
  async function submit(event) {
    event.preventDefault(); setBusy(true); setError("");
    try {
      const booking = await api("/api/bookings", { method: "POST", body: JSON.stringify({ screeningId: selection.screeningId, seatIds: selection.seatIds, customerEmail: user.email, customerName: user.name, customerMobile: user.mobileNumber, paymentMethod: payment }) });
      sessionStorage.removeItem(SELECTION_KEY); navigate("/confirmation/" + booking.bookingCode);
    } catch (problem) { setError(problem.message); }
    finally { setBusy(false); }
  }
  return <div className="wrap narrow"><Link className="back" to={"/screenings/" + selection.screeningId + "/seats"}>← Change seats</Link><div className="section-title"><div><p className="eyebrow">Almost time for the show</p><h2>Review your booking</h2></div><span className="pill">STEP 02 / 03</span></div><div className="checkout-grid"><section className="paper"><p className="eyebrow">Your tickets</p><h3>{chosen.length ? chosen.map((seat) => seat.code).join(", ") : "Loading seats…"}</h3><p className="sum-line"><span>Tickets ({chosen.length})</span><b>{money(subtotal)}</b></p><p className="sum-line"><span>Booking fee</span><b>{money(30)}</b></p><p className="sum-line total"><span>Total amount</span><b>{money(subtotal + 30)}</b></p></section><form className="paper form" onSubmit={submit}><p className="eyebrow">Payment</p><h3>Choose a payment method</h3>{["UPI", "Card", "Net banking"].map((method) => <label className="pay-option" key={method}><input type="radio" name="payment" checked={payment === method} onChange={() => setPayment(method)} /> {method}</label>)}{error && <p className="error">{error}</p>}<button className="button primary wide" disabled={busy || !chosen.length}>{busy ? "Confirming…" : "Confirm booking →"}</button><small className="muted">Demo checkout does not collect payment.</small></form></div></div>;
}

function ConfirmationPage() {
  const { bookingCode } = useParams();
  const [booking, setBooking] = useState(null);
  const [error, setError] = useState("");
  useEffect(() => { api("/api/bookings/" + encodeURIComponent(bookingCode)).then(setBooking).catch((problem) => setError(problem.message)); }, [bookingCode]);
  if (error) return <Problem message={error} />;
  if (!booking) return <Loading label="Preparing your ticket" />;
  return <div className="wrap confirmation"><div className="success">✓</div><p className="eyebrow">Booking confirmed</p><h1>Your seat is waiting.</h1><p className="muted">Keep this booking code handy at the cinema.</p><section className="ticket"><div className="ticket-head"><b>VELVET SCREEN</b><span>ADMIT ONE</span></div><h2>{booking.movieTitle}</h2><div className="ticket-info"><div><small>SHOWTIME</small><b>{time(booking.showTime)}</b></div><div><small>SCREEN</small><b>{booking.hallName}</b></div><div><small>SEATS</small><b>{booking.seatCodes.join(", ")}</b></div></div><div className="booking-code"><small>BOOKING CODE</small><b>{booking.bookingCode}</b></div><p className="sum-line total"><span>Total</span><b>{money(booking.totalAmount)}</b></p></section><div className="actions"><Link className="button primary" to="/my-tickets">View my tickets →</Link><Link className="button secondary" to="/now-playing">Browse more films</Link></div></div>;
}

function TicketsPage() {
  const [bookings, setBookings] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);
  useEffect(() => { api("/api/bookings").then(setBookings).catch((problem) => setError(problem.message)).finally(() => setLoading(false)); }, []);
  if (loading) return <Loading label="Loading your tickets" />;
  if (error) return <Problem message={error} />;
  return <div className="wrap"><div className="section-title"><div><p className="eyebrow">Your cinema plans</p><h2>My tickets</h2></div><Link className="button primary" to="/movies">Book a film →</Link></div>{bookings.length ? <div className="ticket-list">{bookings.map((booking) => <Link className="booking-row" to={"/confirmation/" + booking.bookingCode} key={booking.bookingCode}><img src={booking.posterUrl} alt="" /><div><small>{booking.bookingCode}</small><h3>{booking.movieTitle}</h3><p>{time(booking.showTime)} · {booking.hallName}</p></div><b>{booking.seatCodes.join(", ")} · {money(booking.totalAmount)}</b><span>→</span></Link>)}</div> : <div className="empty"><h3>No bookings yet</h3><p>Your confirmed tickets will appear here.</p><Link className="button primary" to="/movies">Explore movies</Link></div>}</div>;
}

function Loading({ label }) { return <div className="loading"><i />{label}</div>; }
function Problem({ message }) { return <div className="wrap problem"><h2>Something went wrong</h2><p>{message}</p><Link className="button secondary" to="/now-playing">Back to movies</Link></div>; }

export default App;
