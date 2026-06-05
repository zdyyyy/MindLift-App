# MindLift

MindLift is a mental wellness application that helps users track mood, journal their thoughts, discover calming music, find nearby gyms, and chat with a supportive AI companion.

This repository contains two implementations:

- **`app/`** — the original Android app with yoga pose detection
- **`backend/` + `frontend/`** — a full-stack web rewrite (Spring Boot + React)

## Features

- **Authentication** — user sign-up and login with JWT
- **Diary** — text or voice journaling with mood analysis (OpenAI when configured; rule-based fallback otherwise)
- **Music** — browse genres and play songs
- **Map** — discover nearby gyms (Google Places when configured; demo data otherwise) and leave reviews
- **Mood trends** — mood history, statistics, and next-day mood prediction
- **AI chat** — supportive companion conversations (OpenAI when configured; simple fallback otherwise)
- **Async mood updates** — RabbitMQ publishes mood events after diary/chat entries and consumers sync the user's current mood

## Project Structure

```
MindLift-App/
├── app/                 # Original Android app (Kotlin, yoga pose detection)
├── backend/             # Spring Boot 3 REST API
│   ├── src/main/java/   # Controllers, services, security, messaging
│   └── docker-compose.yml
├── frontend/            # React 18 + Vite + TypeScript SPA
│   └── src/pages/       # Diary, music, map, mood, chat, etc.
└── README-WEB.md        # Additional web setup notes (Chinese)
```

## Tech Stack

| Layer | Technologies |
|-------|--------------|
| Web frontend | React 18, TypeScript, Vite, React Router |
| Web backend | Spring Boot 3, Spring Security, JPA, JWT |
| Database | H2 (dev), Flyway migrations (prod) |
| Messaging | RabbitMQ |
| Caching | Caffeine |
| Android | Kotlin, Gradle, Hilt |

## Prerequisites

- **Web**
  - JDK 17+
  - Maven 3.8+
  - Node.js 18+
  - Docker (for RabbitMQ in development)
- **Android**
  - Android Studio with the Android SDK

## Quick Start (Web)

### 1. Start RabbitMQ

RabbitMQ is enabled by default. Start the broker with Docker:

```bash
cd backend
docker compose up -d
```

Management UI: http://localhost:15672 (`guest` / `guest`)

To disable RabbitMQ and process mood updates synchronously, set `mindlift.rabbitmq.enabled: false` in `application-dev.yml`.

### 2. Start the backend

```bash
cd backend
mvn spring-boot:run
```

API base URL: `http://localhost:8081`

Optional environment variables:

```bash
# Windows
set OPENAI_API_KEY=sk-...
set GOOGLE_MAPS_API_KEY=AIza...

# macOS / Linux
export OPENAI_API_KEY=sk-...
export GOOGLE_MAPS_API_KEY=AIza...
```

H2 console: `http://localhost:8081/h2-console`  
JDBC URL: `jdbc:h2:file:./data/mindlift`

### 3. Start the frontend

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173 in your browser. In development, Vite proxies `/api` requests to the backend.

### Demo account

On first startup, the backend seeds a demo user and sample music data:

| Field | Value |
|-------|-------|
| Username | `demo` |
| Password | `demo123` |

Four genres and sample tracks (SoundHelix MP3s) are included.

## API Overview

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/api/auth/signup` | Register a new user |
| `POST` | `/api/auth/login` | Log in and receive a JWT |
| `GET` | `/api/auth/me` | Get the current user (Bearer token required) |
| `POST` | `/api/diary` | Add a diary entry `{ "text": "..." }` |
| `GET` | `/api/diary?date=2026-05-17` | Fetch diary entries by date |
| `GET` | `/api/music/genres` | List music genres |
| `GET` | `/api/music/genres/{id}/songs` | List songs in a genre |
| `GET` | `/api/places/nearby?lat=&lng=` | Find nearby gyms |
| `POST` | `/api/places/reviews` | Submit a place review |
| `GET` | `/api/mood/trend?days=30` | Mood history and statistics |
| `GET` | `/api/mood/predict` | Predict tomorrow's mood |
| `GET` | `/api/chat/history` | Chat message history |
| `POST` | `/api/chat` | Send a chat message `{ "message": "..." }` |

Health checks (no auth required): `GET /actuator/health`, `GET /actuator/info`

## Configuration

Use environment variables for secrets — do not commit them to the repository:

```bash
OPENAI_API_KEY=sk-...
GOOGLE_MAPS_API_KEY=AIza...
MINDLIFT_JWT_SECRET=your-production-secret-at-least-32-chars
```

Profiles:

- `dev` — default, H2 file database, RabbitMQ enabled
- `prod` — production settings with Flyway migrations

Run with a specific profile:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

## Running Tests

```bash
cd backend
mvn test
```

Tests include Spring Boot integration tests, WebMvc tests, JWT unit tests, and messaging handler tests.

## Android App

The original Android project lives in `app/`. Open the repository root in Android Studio and run the `app` module on a device or emulator.

## License

This project is provided as-is for educational and demonstration purposes.
