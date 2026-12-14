# Movie Ticket Booking

A movie-ticket booking MVP built with React, Spring Boot, and PostgreSQL.

## Features

- Browse seeded movies, showtimes, and live seat availability.
- Register and sign in using BCrypt passwords and JWTs.
- Select seats and confirm a simulated booking.
- Prevent duplicate seat reservations with a PostgreSQL unique constraint and transaction.
- View booking history.

## Requirements

- Java 21 and Maven 3.9+
- Node.js 20+ and npm
- PostgreSQL 14+

## Run locally

1. Create a PostgreSQL role and database using the steps in [backend/README.md](./backend/README.md).
2. In one terminal:

   ```powershell
   cd backend
   mvn spring-boot:run
   ```

   On startup, Flyway creates the tables and inserts sample movies, theatres, seats, and showtimes.
3. In another terminal:

   ```powershell
   cd frontend
   npm install
   npm run dev
   ```

4. Open the Vite URL shown in the terminal (normally `http://localhost:5173`). The frontend proxies `/api` requests to Spring Boot on port `8080`.

## Checks

```powershell
cd backend
mvn test
mvn package
```

```powershell
cd frontend
npm run build
```

See [backend/API.md](./backend/API.md) for the API contract. Never use the development JWT secret in a deployed environment.