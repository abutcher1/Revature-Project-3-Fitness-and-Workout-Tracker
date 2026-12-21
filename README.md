# Fitness & Workout Tracker

Full-stack app: **React + TypeScript (Vite)** frontend and **Spring Boot 4 (Java 21)** REST API.

```
.
├── backend/    Spring Boot API  (http://localhost:8080)
└── frontend/   React SPA        (http://localhost:5173)
```

## Prerequisites

- Java 21+
- Node.js 20+ and npm

Maven isn't required to be installed; use the bundled wrapper (`mvnw`).

## Running locally

Run the backend and frontend in two terminals.

**Backend**

```bash
cd backend
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

The `dev` profile is active by default and uses an in-memory H2 database (data resets on restart).
H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:fitness`, user `sa`, no password).
Health check: http://localhost:8080/actuator/health

**Frontend**

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173. Vite proxies `/api/*` requests to the backend, so no CORS setup is needed in dev.

## Tests and checks

```bash
cd backend && ./mvnw test
cd frontend && npm run lint && npm run build
```

## Project structure

### Backend (`backend/src/main/java/com/revature/fitness`)

| Package      | Responsibility                                              |
|--------------|-------------------------------------------------------------|
| `controller` | REST endpoints under `/api/...`                             |
| `service`    | Business logic and transactions                             |
| `repository` | Spring Data JPA repositories                                |
| `model`      | JPA entities                                                |
| `dto`        | Request/response records (entities never leave the service) |
| `exception`  | Custom exceptions plus a global handler (problem+json)      |
| `config`     | CORS and other configuration                                |

Feature packages are empty for now; `exception` and `config` hold shared setup.

### Frontend (`frontend/src`)

| Folder        | Responsibility                                       |
|---------------|------------------------------------------------------|
| `api/`        | Shared axios client; add one module per resource     |
| `types/`      | TypeScript types mirroring backend DTOs              |
| `pages/`      | Route-level components                               |
| `components/` | Shared UI (layout, nav, etc.)                        |
| `router.tsx`  | Route definitions                                    |

## Configuration

| Variable                 | Where    | Default                 | Purpose                               |
|--------------------------|----------|-------------------------|---------------------------------------|
| `SPRING_PROFILES_ACTIVE` | backend  | `dev`                   | `dev` (H2) or `prod` (PostgreSQL)     |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | backend (prod) | none | PostgreSQL connection          |
| `CORS_ALLOWED_ORIGINS`   | backend  | `http://localhost:5173` | Comma-separated allowed origins       |
| `PORT`                   | backend  | `8080`                  | Server port                           |
| `VITE_API_BASE_URL`      | frontend | `/api`                  | API base URL for deployed builds      |
