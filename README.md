# Velvet Screen | Movie Ticket Booking

[![Java 17](https://img.shields.io/badge/Java-17-blue?logo=openjdk)](https://openjdk.org/) [![React](https://img.shields.io/badge/React-19-149eca?logo=react)](https://react.dev/) [![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.1-6db33f?logo=springboot)](https://spring.io/projects/spring-boot)

Velvet Screen is a premium React cinema app backed by a Spring Boot REST API. The Now Showing dashboard highlights six current titles; the paginated Movie Collection shows four larger cards per page with uncropped posters. Use the member sidebar to navigate to showtimes, choose seats, and revisit confirmed tickets.

**Ready to run:** [Open the local app](http://localhost:8080/login) after starting `run.bat`.

## Explore

| [Quick start](#quick-start) | [React development](#develop-the-react-app) | [Screens](#screens) | [Booking flow](#booking-flow) | [API](#rest-api) | [Database](#database) | [Troubleshooting](#troubleshooting) |
|---|---|---|---|---|---|---|

## Quick start

### Requirements

- Java 17 or newer
- Windows for the included batch launchers

### Start the app

From the project root, run:

```powershell
.\run.bat
```

Open [http://localhost:8080/login](http://localhost:8080/login). The React production bundle is included, so Node.js is only needed when developing the frontend.

The local H2 database is created in memory and seeded with sample movies, screenings, seats, and a demo account. Its data resets when the app stops.

| Demo login | Value |
|---|---|
| Email | `demo@grandlumiere.com` |
| Password | `movie123` |

<details>
<summary>Start Spring Boot with Maven directly</summary>

The project includes Maven in `.maven`. From PowerShell:

```powershell
.\.maven\apache-maven-3.9.9\bin\mvn.cmd "-Dspring-boot.run.profiles=h2" spring-boot:run
```

</details>

## Develop the React app

Use Node.js 20.19+ or 22.12+ with npm. Start Spring Boot in one terminal:

```powershell
.\run.bat
```

In a second terminal, from the project root:

```powershell
cd frontend
npm install
npm run dev
```

Open [http://localhost:5173](http://localhost:5173). Vite proxies `/api` calls to Spring Boot on port 8080.

After changing frontend code, regenerate the production bundle:

```powershell
npm run build
```

Vite writes the built app to `src/main/resources/static`, which Spring Boot serves.

## Screens

After signing in, use the premium member sidebar to move between Now showing, Movie collection, and My tickets. On small screens, the sidebar opens as a slide-in drawer and closes after navigation or when the page backdrop is tapped.

The account screen has **Sign in** and **Create account** tabs. New members register with their name, email, mobile number, and password; the password is stored as a BCrypt hash. Successful registration signs the new member in automatically.

| Route | What it does |
|---|---|
| `/login` | Sign in to the demo account |
| `/now-playing` | Browse and search available movies |
| `/movies` | Filter the movie catalog by language |
| `/movies/{id}` | View a film and choose a showtime |
| `/screenings/{id}/seats` | Select seats and view nearby alternatives |
| `/checkout` | Review the seat selection and confirm the demo booking |
| `/confirmation/{bookingCode}` | View the confirmed ticket |
| `/my-tickets` | Review your bookings |

## Booking flow

```mermaid
flowchart LR
    A[Sign in] --> B[Browse movies]
    B --> C[Choose a showtime]
    C --> D[Select seats]
    D --> E[Checkout]
    E --> F[Confirmation]
    F --> G[My tickets]
```

Seat booking uses a database transaction and pessimistic locking, so two customers cannot reserve the same seat. Checkout records a demo payment method; it does not collect payment.

## REST API

API endpoints use the signed-in browser session. Requests without a session receive `401 Unauthorized`; login is the public exception.

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/auth/login` | Authenticate and create a session |
| `POST` | `/api/auth/register` | Create a customer account and session |
| `GET` | `/api/auth/me` | Return the current customer |
| `POST` | `/api/auth/logout` | End the current session |
| `GET` | `/api/movies` | List active movies with showtimes |
| `GET` | `/api/screenings/{id}/seats` | Read the screening seat map |
| `GET` | `/api/screenings/{id}/alternatives?seat=D6` | Recommend nearby available seats |
| `POST` | `/api/bookings` | Create a booking for selected seats |
| `GET` | `/api/bookings` | List the signed-in customer's bookings |
| `GET` | `/api/bookings/{bookingCode}` | Read one of the customer's bookings |

<details>
<summary>Booking request shape</summary>

```json
{
  "screeningId": 1,
  "seatIds": [1, 2],
  "customerEmail": "demo@grandlumiere.com",
  "customerName": "Alex Morgan",
  "customerMobile": "+91 98765 43210",
  "paymentMethod": "UPI"
}
```

The backend takes customer identity from the authenticated session.

</details>

## Database

### H2 local mode

`run.bat` starts the H2 profile. It needs no database installation.

### MySQL mode

Create the `grand_lumiere` database, then configure the environment and start the app:

```powershell
$env:MYSQL_URL = "jdbc:mysql://localhost:3306/grand_lumiere?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:MYSQL_USER = "grand_lumiere"
$env:MYSQL_PASSWORD = "your-password"
.\run-mysql.bat
```

## Project layout

```text
frontend/
  src/                         React screens and styles
  vite.config.js               Vite dev proxy and production output
src/main/java/com/grandlumiere/booking/
  config/                      Session and application configuration
  controller/                  REST API and SPA fallback routes
  dto/                         API request and response records
  model/                       JPA entities
  repository/                  Spring Data repositories
  service/                     Booking, customer, and seat recommendation logic
src/main/resources/
  static/                      Built React app and movie posters
pom.xml                        Spring Boot dependencies and build
run.bat                        Windows launcher with H2
run-mysql.bat                  Windows launcher with MySQL
```

<details>
<summary>Technology stack</summary>

- Java 17 and Spring Boot 3.4.1
- React, React Router, and Vite
- Spring MVC REST, validation, and session-based authentication
- Spring Data JPA and Hibernate
- H2 local database or MySQL
- BCrypt password hashing

</details>

## Troubleshooting

<details>
<summary>Port 8080 is busy</summary>

Choose a different port, then start the app:

```powershell
$env:PORT = "9090"
.\run.bat
```

Open `http://localhost:9090/login`.

</details>

<details>
<summary>Vite reports an unsupported Node.js version</summary>

Use Node.js 20.19+ or 22.12+ for this Vite setup.

</details>

<details>
<summary>Login does not work</summary>

Restart H2 mode and use the demo login above. The in-memory account is recreated at startup.

</details>

## License

Copyright © 2026 Siddharth Kumar. All rights reserved. See [LICENSE](./LICENSE). Third-party assets and dependencies remain subject to their respective owners' rights and licenses.
