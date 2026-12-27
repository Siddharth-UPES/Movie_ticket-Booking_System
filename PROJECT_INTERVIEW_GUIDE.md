# Project Interview Guide

This guide explains the project from the code outward and gives you a clear way to present it in an interview.

## Project links and demo

- **Live app:** https://velvet-screen.onrender.com
- **Source repository:** https://github.com/Siddharth-UPES/Movie_ticket-Booking_System
- **Demo email:** `demo@grandlumiere.com`
- **Demo password:** `movie123`

The public Render service uses an in-memory H2 database for demonstration. Data, including bookings and newly registered accounts, can reset when the service restarts. Render's free service can also sleep when idle, so the first page load may take longer.

## 30-second introduction

> I built Velvet Screen, a full-stack movie ticket booking application. The frontend uses React and React Router, while a Java 17 Spring Boot backend exposes REST APIs and uses Spring Data JPA with H2 for the hosted demo or MySQL for persistent local/deployed use. Customers can create an account, browse movies and screenings, choose seats, check out, and view their tickets. The main engineering problem I addressed was preventing two customers from booking the same seat, which I handle with a database transaction and pessimistic row locks.

Say this in your own words and be ready to show the booking flow and the lock implementation.

## What the application does

1. A visitor signs in with the demo account or creates an account.
2. The app shows movies, filters the catalogue, and displays screenings for a selected movie.
3. A customer opens a screening's seat map and chooses vacant seats. If a seat is unavailable, the app can show nearby alternatives.
4. At checkout, the backend checks the seats again, calculates the subtotal and booking fee, marks seats occupied, and saves a booking with a unique code.
5. The confirmation screen and **My tickets** page read the booking associated with the signed-in customer.

The checkout records a demo payment method. It does not charge a card or contact a payment processor.

## Architecture

```mermaid
flowchart LR
    Browser[React app] -->|HTTP and session cookie| API[Spring Boot controllers]
    API --> Services[Booking and customer services]
    Services --> Repositories[Spring Data JPA repositories]
    Repositories --> DB[(H2 demo or MySQL)]
    Services --> SMS[Demo SMS gateway]
```

### Frontend

- `frontend/src/App.jsx` contains the screens, navigation, forms, and API calls.
- React Router handles routes such as `/movies/:movieId` and `/screenings/:screeningId/seats`.
- During development, Vite runs at port 5173 and proxies `/api` to Spring Boot at port 8080.
- `npm run build` writes the production frontend to `src/main/resources/static`. Spring Boot then serves both the UI and API from one origin, avoiding a separate production frontend service and CORS setup.

### Backend

- Controllers accept HTTP requests and map them to DTOs.
- Services hold business rules: `CustomerService`, `BookingService`, and `SeatRecommendationService`.
- Spring Data repositories handle persistence. `SeatRepository` contains the query that locks seats for booking.
- JPA entities represent movies, screenings, seats, customers, and bookings.
- `SpaController` forwards browser routes back to `index.html`, so direct navigation and browser refreshes work for the React application.

### Main data relationships

- One movie has many screenings.
- One screening has many seats.
- A booking belongs to one screening and stores the selected seat IDs, customer details, price breakdown, payment method label, timestamp, and booking code.
- A database uniqueness constraint prevents duplicate row/column seat coordinates within the same screening.

## The most important engineering decision: safe seat booking

A seat map can become stale: two people can see the same seat as vacant and submit checkout at nearly the same time. Checking availability only in the browser would allow both requests to pass.

`BookingService.createBooking` solves this in one transaction:

1. Remove duplicate seat IDs from the request.
2. Load the requested seats for the chosen screening using `findForUpdateByScreeningAndIds`.
3. The repository query uses `PESSIMISTIC_WRITE` and orders the locked rows by ID. A competing booking for those rows waits for the first transaction.
4. Verify every requested seat exists and is still `VACANT`.
5. Mark seats `OCCUPIED`, calculate the total, and save the booking before the transaction completes.
6. If a seat is already occupied, throw `SeatUnavailableException`; the API returns HTTP `409 Conflict` and the transaction rolls back.

This makes the database the final authority. The frontend seat map is useful for selection, but checkout revalidates it. Ordering the lock query also gives concurrent requests a consistent lock order, which helps reduce deadlock risk.

## Login and request security

- Passwords are stored as BCrypt hashes. Registration normalizes email to lowercase and checks for an existing account.
- Successful login stores the customer in the server-side HTTP session. The browser sends the session cookie with later same-origin requests.
- `AuthInterceptor` protects `/api/**` except login and registration. Requests without a customer session receive `401 Unauthorized`.
- Booking creation takes customer identity from the session and builds an authenticated request on the server. It does not trust customer email, name, or phone supplied by the browser.
- Booking lookup also checks that the booking belongs to the current session's customer.

This is a project-level session authentication implementation. For a larger production service, I would add stronger operational controls such as rate limits, CSRF review for cookie-authenticated writes, centralized session storage for multiple app instances, and a managed persistent database.

## API map

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/auth/login` | Verify credentials and start a session |
| `POST` | `/api/auth/register` | Create an account and start a session |
| `GET` | `/api/auth/me` | Read the signed-in customer |
| `POST` | `/api/auth/logout` | Invalidate the session |
| `GET` | `/api/movies` | List active movies and screenings |
| `GET` | `/api/screenings/{id}/seats` | Return a screening seat map |
| `GET` | `/api/screenings/{id}/alternatives?seat=D6` | Recommend up to three nearby vacant seats |
| `POST` | `/api/bookings` | Validate seats and create a booking |
| `GET` | `/api/bookings` | List the current customer's bookings |
| `GET` | `/api/bookings/{bookingCode}` | Return one of the current customer's bookings |

Request validation uses Jakarta Bean Validation. Missing resources return `404`, invalid requests return `400`, and seats no longer available return `409`.

## Challenges and how the implementation addresses them

Use these as technical explanations based on the implementation. Describe them as design problems you solved; don't claim a real production incident unless you actually experienced one.

### Challenge: avoid double booking

**Problem:** A seat may be selected by multiple customers before either checkout request finishes.
**Approach:** Lock the selected database rows inside `@Transactional`, verify their status after acquiring the lock, then update seats and save the booking atomically. A losing request receives a conflict response.

### Challenge: don't trust data from the browser

**Problem:** A client could alter customer details in a booking request or submit stale seat selections.
**Approach:** The authenticated session supplies the customer identity. Seat prices come from persisted seat records, and totals are calculated by the backend using `BigDecimal`.

### Challenge: keep the React app and API simple to deploy

**Problem:** A separately hosted frontend and backend would require separate configuration and cross-origin handling.
**Approach:** Vite builds the React assets into Spring Boot's static resources. In production, one service serves the UI and `/api` endpoints from the same origin. The Dockerfile builds the Java app and Render's Blueprint declares the web service and `PORT` binding.

### Challenge: make sample data available for a demo

**Problem:** An interviewer needs a working account and movies without manually entering records.
**Approach:** `DataSeeder` creates a demo account, movies, screenings, and seats at startup. The hosted Blueprint selects H2 for easy demonstration. Its data is deliberately temporary; MySQL is available through environment variables when persistence is needed.

### Challenge: recommend nearby seats

**Problem:** When a seat is taken, customers need useful alternatives rather than just a failure.
**Approach:** `SeatRecommendationService` scores vacant seats by row and column distance, adds a small center-seat preference, sorts by score, and returns up to three options. This is a simple deterministic heuristic, not machine learning.

## Database and deployment choices

### H2 demo profile

The Render Blueprint sets `SPRING_PROFILES_ACTIVE=h2`. H2 runs in memory and the schema is recreated on service restart. This keeps the public demo simple and avoids requiring a separate database service.

### MySQL profile

For persistent data, the app can use MySQL by setting `MYSQL_URL`, `MYSQL_USER`, and `MYSQL_PASSWORD` and not selecting the H2 profile. Keep credentials in the host's secret environment settings, not in source control. The current MySQL profile uses Hibernate `ddl-auto=update`; a production system would normally manage schema changes with versioned migrations.

### Render deployment

The repository contains `Dockerfile` and `render.yaml`. The Dockerfile packages the Spring Boot app into a runtime image. The Blueprint creates a web service and selects the demo H2 profile. The server reads `PORT`, which Render supplies. The public service may spin down while idle on its free plan, so the first request can be slow.

## Project structure

```text
frontend/src/                       React screens and styles
src/main/java/.../controller/       REST, authentication, SPA routes, errors
src/main/java/.../service/          Booking, customer, seat suggestions, demo SMS
src/main/java/.../repository/       Spring Data JPA data access
src/main/java/.../model/            Movie, screening, seat, customer, booking
src/main/java/.../dto/              Validated request and response shapes
src/main/java/.../config/           Session interceptor, data seeding, app config
src/main/resources/static/          Production React bundle and poster images
Dockerfile                          Container build and runtime
render.yaml                         Render service definition
```

## Interview questions to practice

### Why use pessimistic locking here?

Seat inventory has a direct conflict: two transactions cannot both sell the same seat. Pessimistic row locks serialize checkout for the selected rows, so the second transaction checks the updated state after the first finishes. Optimistic locking could also work, but would require handling version conflicts and retry or failure behavior.

### Why use `BigDecimal` for prices?

Binary floating-point values can represent many decimal fractions imprecisely. `BigDecimal` is used for seat prices, subtotal, fee, and total so money calculations use decimal arithmetic.

### How do you ensure users see only their tickets?

Every protected API request needs a session. The booking list queries by the session customer's email, and a single-booking lookup verifies ownership before returning the booking.

### Does the demo make real payments or send real SMS messages?

No. The selected payment method is recorded as a demo value. `DemoSmsGateway` prints a confirmation message to the server log and reports whether a mobile number was available; it is not connected to an SMS provider.

### What would you improve next?

I would add automated tests for concurrent booking requests and session ownership, introduce a persistent managed database and schema migrations, add expiring seat holds, and integrate payment and SMS providers behind explicit interfaces. I would also add request rate limiting and production session/CSRF controls.

### How would you explain the main trade-off?

The H2 hosted demo is quick for interviewers to open and explore, but it is not durable storage. For a real booking service, I would choose a managed relational database, migrations, backups, and operational monitoring.

## Local run steps

1. Install Java 17 or newer.
2. From the project root, run `run.bat` on Windows.
3. Open `http://localhost:8080/login`.
4. Sign in with `demo@grandlumiere.com` / `movie123`.

For React development, run `npm install` and `npm run dev` from `frontend` while Spring Boot is running.