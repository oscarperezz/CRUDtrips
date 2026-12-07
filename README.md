# MyTrips — Personal Travel Planner REST API

## Topic Description

**MyTrips** is a backend-only CRUD REST API built with Java and Spring Boot for planning and tracking personal trips. Each authenticated user can register, log in with JWT, and manage their own travel itineraries (destination, country, travel dates, budget, status, and notes).

This topic was chosen because travel planning naturally combines diverse data types (text, currency/numeric budgets, date ranges, and trip lifecycle statuses), clear user ownership (each user manages only their own trips), and practical filtering (by status, country, or destination).

---

## Data Model

```mermaid
erDiagram
    USERS ||--o{ TRIPS : owns
    USERS {
        BIGINT id PK
        VARCHAR(50) username UK
        VARCHAR(100) email UK
        VARCHAR(255) password
        VARCHAR(20) role
        TIMESTAMP created_at
    }
    TRIPS {
        BIGINT id PK
        VARCHAR(100) destination
        VARCHAR(100) country
        DATE start_date
        DATE end_date
        NUMERIC(12_2) budget
        VARCHAR(20) status
        VARCHAR(1000) notes
        BIGINT user_id FK
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
```

### `users` Table

| Column | Type | Constraints |
|---|---|---|
| `id` | `BIGINT` | Primary key, auto-generated |
| `username` | `VARCHAR(50)` | Unique, not null |
| `email` | `VARCHAR(100)` | Unique, not null, valid email |
| `password` | `VARCHAR(255)` | Not null, BCrypt hash |
| `role` | `VARCHAR(20)` | Not null, default `USER` |
| `created_at` | `TIMESTAMP` | Not null, set automatically |

### `trips` Table

| Column | Type | Constraints |
|---|---|---|
| `id` | `BIGINT` | Primary key, auto-generated |
| `destination` | `VARCHAR(100)` | Not null, not blank |
| `country` | `VARCHAR(100)` | Not null, not blank |
| `start_date` | `DATE` | Not null |
| `end_date` | `DATE` | Not null, must be on or after `start_date` |
| `budget` | `NUMERIC(12, 2)` | Not null, `>= 0.00` |
| `status` | `VARCHAR(20)` | Not null (`PLANNED`, `ONGOING`, `COMPLETED`, `CANCELLED`) |
| `notes` | `VARCHAR(1000)` | Optional |
| `user_id` | `BIGINT` | Foreign key to `users(id)`, not null |
| `created_at` | `TIMESTAMP` | Not null, set automatically |
| `updated_at` | `TIMESTAMP` | Not null, updated automatically |

---

## Prerequisites

- **Java 21** (or Java 17+)
- **Maven 3.9+**
- **PostgreSQL 14+**
- **Postman** (for testing the API collection)

---

## Database Setup

Create a PostgreSQL database named `mytrips`:

```bash
createdb mytrips
```

Or inside `psql`:

```sql
CREATE DATABASE mytrips;
```

Tables (`users` and `trips`) are created and updated automatically by Hibernate (`spring.jpa.hibernate.ddl-auto=update`) when the application starts.

---

## Environment Variables

No secrets are hard-coded in the repository. Configure the following environment variables before running the application (see `.env.example`):

| Variable | Required | Description | Example |
|---|---|---|---|
| `DB_USER` | Yes | PostgreSQL username | `postgres` (or your macOS user) |
| `DB_PASSWORD` | No (defaults to empty) | PostgreSQL password | `secretpassword` |
| `JWT_SECRET` | Yes | Signing secret for HS256 JWTs (at least 32 characters) | `my-super-strong-random-jwt-secret-key-32+` |
| `JWT_EXPIRATION_MS` | No (defaults to `3600000`) | Token expiration time in milliseconds (1 hour = `3600000`) | `3600000` |

Example in macOS / Linux terminal:

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
export DB_USER=$(whoami)
export DB_PASSWORD=""
export JWT_SECRET="replace-with-a-strong-random-secret-at-least-32-chars-long"
export JWT_EXPIRATION_MS=3600000
```

---

## Running the Application

```bash
mvn spring-boot:run
```

The API will start on `http://localhost:8080`.

---

## API Endpoints

Base path: `/api`

### Authentication (Public)

| Method | Endpoint | Description | Success Status |
|---|---|---|---|
| `POST` | `/api/auth/register` | Register a new user | `201 Created` |
| `POST` | `/api/auth/login` | Authenticate and receive a JWT | `200 OK` |

### Trips (Authenticated — requires `Authorization: Bearer <token>`)

| Method | Endpoint | Description | Success Status |
|---|---|---|---|
| `POST` | `/api/trips` | Create a new trip | `201 Created` |
| `GET` | `/api/trips` | List authenticated user's trips (supports `page`, `size`, `status`, `country`, `destination`) | `200 OK` |
| `GET` | `/api/trips/{id}` | Get a single trip by ID (owner only) | `200 OK` |
| `PUT` | `/api/trips/{id}` | Full update of a trip by ID (owner only) | `200 OK` |
| `DELETE` | `/api/trips/{id}` | Delete a trip by ID (owner only) | `204 No Content` |

### Example Trip Request (`POST /api/trips` & `PUT /api/trips/{id}`)

```json
{
  "destination": "Kyoto",
  "country": "Japan",
  "startDate": "2026-11-01",
  "endDate": "2026-11-12",
  "budget": 2400.00,
  "status": "PLANNED",
  "notes": "Visit Fushimi Inari and Arashiyama"
}
```

### Error Response Format

All error responses (`400`, `401`, `403`, `404`, `409`, `500`) follow a consistent JSON format:

```json
{
  "timestamp": "2026-10-19T17:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Trip with id 5 not found",
  "path": "/api/trips/5"
}
```

Validation errors (`400 Bad Request`) also include a `fieldErrors` map detailing each invalid field.

---

## Importing and Running the Postman Collection

1. Open **Postman**.
2. Click **Import** and select both files from the `postman/` folder:
   - `postman/mytrips.postman_collection.json`
   - `postman/mytrips.postman_environment.json`
3. In the top-right environment selector, choose **MyTrips Local**.
4. Make sure the Spring Boot application is running on `http://localhost:8080` against a clean `mytrips` database.
5. Open the **MyTrips REST API** collection and click **Run** (Collection Runner) to execute all requests and automated test assertions end-to-end.
