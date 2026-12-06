# QueueFree Backend

Spring Boot backend for the QueueFree slot-booking and virtual queue app.

## Stack
- **Java 21** + **Spring Boot 3.3**
- **PostgreSQL 16** (via JPA + Flyway)
- **Firebase Auth** (ID token verification)
- **WebSocket** (live queue position updates)

## Getting Started

### 1. Prerequisites
- Java 21
- Docker & Docker Compose
- A Firebase project with a service account JSON

### 2. Firebase setup
Download your service account JSON from Firebase Console → Project Settings → Service Accounts and place it at:
```
src/main/resources/firebase-service-account.json
```
This file is gitignored — never commit it.

### 3. Start the database
```bash
docker-compose up -d postgres
```

### 4. Run the app
```bash
./mvnw spring-boot:run
```
The server starts at `http://localhost:8080`.

## API Reference

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| GET | `/api/places` | No | List places. Query params: `lat`, `lng`, `radius`, `category` |
| GET | `/api/places/{id}` | No | Place detail with services |
| GET | `/api/places/{placeId}/services/{serviceId}/slots?date=YYYY-MM-DD` | No | Available slots |
| POST | `/api/bookings` | Yes | Create booking |
| GET | `/api/bookings` | Yes | User's bookings |
| GET | `/api/bookings/{id}` | Yes | Single booking |
| DELETE | `/api/bookings/{id}` | Yes | Cancel booking |
| PATCH | `/api/bookings/{id}/reschedule` | Yes | Reschedule |
| GET | `/api/tokens/{bookingId}` | Yes | Token + QR data + position + ETA |
| WS | `/ws/queue/{bookingId}` | No* | Live position push every 30s |

*WebSocket auth via `?token=<firebase_id_token>` query param (to be added in `QueueWebSocketHandler`).

## Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `DB_URL` | `jdbc:postgresql://localhost:5432/queuefree` | PostgreSQL URL |
| `DB_USER` | `qf_user` | DB username |
| `DB_PASS` | `qf_pass` | DB password |
| `FIREBASE_SERVICE_ACCOUNT_PATH` | `src/main/resources/firebase-service-account.json` | Path to Firebase credentials |
| `PORT` | `8080` | Server port |

## Project Structure

```
src/main/java/com/queuefree/
├── config/          # Firebase, Security, WebSocket config
├── controller/      # REST controllers
├── dto/             # Request/Response records
├── exception/       # Custom exceptions + global handler
├── model/           # JPA entities
├── repository/      # Spring Data JPA repos
├── scheduler/       # Crowd status refresh (every 5 min)
├── security/        # Firebase token filter
├── service/         # Business logic
└── websocket/       # Live queue push handler
```
