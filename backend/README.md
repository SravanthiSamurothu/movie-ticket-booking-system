# Spring Boot API

Requirements: Java 21, Maven 3.9+, and PostgreSQL 14+.

1. Create a PostgreSQL role and database, for example:

   ```sql
   CREATE USER movie WITH PASSWORD 'movie';
   CREATE DATABASE movie_booking OWNER movie;
   ```

2. Set the database variables and a JWT secret before starting the API. For a local PowerShell session:

   ```powershell
   $env:DATABASE_URL = "jdbc:postgresql://localhost:5432/movie_booking"
   $env:DB_USER = "movie"
   $env:DB_PASSWORD = "movie"
   $env:JWT_SECRET = "local-development-secret-change-this-before-deploying"
   ```

   `JWT_SECRET` must be at least 32 bytes. Use a random secret outside local development; the application refuses to start if the secret is missing.
3. Start the API. Flyway applies the schema and sample data automatically:

   ```powershell
   cd backend
   mvn spring-boot:run
   ```

The API listens on port `8080`. Endpoint shapes are documented in [API.md](./API.md).
