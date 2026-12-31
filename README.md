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
- PostgreSQL 15+ running locally, with a database created once: `CREATE DATABASE fitness_tracker;`

Maven isn't required to be installed; use the bundled wrapper (`mvnw`).

## Running locally

Run the backend and frontend in two terminals.

**Backend**

```bash
cd backend
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

The `dev` profile is active by default and connects to `jdbc:postgresql://localhost:5432/fitness_tracker`
as `postgres`/`postgres`. Create the `fitness_tracker` database first (e.g. in pgAdmin: right-click
**Databases** → **Create** → **Database…**). Hibernate creates the tables on startup.

**If your PostgreSQL password isn't `postgres`**, save it once as a Windows environment variable
(don't edit `application-dev.yml`, since that would commit your password):

```powershell
setx DB_PASSWORD "your-postgres-password"
```

Then fully restart VS Code/your terminal so it picks up the variable. Use `DB_USERNAME` the same way if your user
isn't `postgres`. On macOS/Linux, add `export DB_PASSWORD=...` to your shell profile instead.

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
cd backend && ./mvnw test      # uses in-memory H2 via the `test` profile; no PostgreSQL needed
cd frontend && npm run lint && npm run build
```

Annotate Spring Boot test classes with `@ActiveProfiles("test")` so they also use H2 when run from an IDE.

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
| `config`     | CORS, Spring Security and JWT configuration                 |

Feature packages are empty for now; `exception` and `config` hold shared setup.

### Frontend (`frontend/src`)

| Folder        | Responsibility                                       |
|---------------|------------------------------------------------------|
| `api/`        | Shared axios client (adds the login token); one module per resource |
| `auth/`       | Auth state: `AuthProvider`, `useAuth()`, token storage, form validation |
| `types/`      | TypeScript types mirroring backend DTOs              |
| `pages/`      | Route-level components                               |
| `components/` | Shared UI (layout, nav, etc.)                        |
| `router.tsx`  | Route definitions                                    |

## Authentication

Login uses JWT bearer tokens (Spring Security OAuth2 resource server, BCrypt-hashed passwords).
Every endpoint except register, login and `/actuator/health` requires a token.

| Method | Path                     | Auth | Success                     | Errors                         |
|--------|--------------------------|------|-----------------------------|--------------------------------|
| POST   | `/api/auth/register`     | no   | 201 `{token, expiresAt, user}` | 400 validation, 409 taken   |
| POST   | `/api/auth/login`        | no   | 200 `{token, expiresAt, user}` | 400, 401 bad credentials    |
| GET    | `/api/users/me`          | yes  | 200 user                    | 401                            |
| PUT    | `/api/users/me`          | yes  | 200 user (`username`, `email`) | 400, 401, 409               |
| PUT    | `/api/users/me/password` | yes  | 204 (`currentPassword`, `newPassword`) | 400, 401            |

Logout is client-side: the frontend discards the token, and tokens expire after `JWT_EXPIRATION_MINUTES`.

**Calling protected endpoints** (Postman, curl): log in, then send `Authorization: Bearer <token>`.

**Ownership checks in feature services:** inject `CurrentUserService`.

```java
// Owner of a new record
workout.setOwner(currentUserService.getCurrentUser());

// Only the owner's records (404 for anyone else's)
workoutRepository.findByIdAndOwnerId(id, currentUserService.getCurrentUserId())
        .orElseThrow(() -> new ResourceNotFoundException("Workout", id));
```

Map the relationship from your entity with `@ManyToOne(optional = false) private User owner;`.
Backend tests that call protected endpoints can use `.with(jwt().jwt(j -> j.subject("<userId>")))`
from `spring-security-test`.

**Frontend auth for feature pages:**

- Put pages that need a login under the `ProtectedRoute` entry in `router.tsx`; logged-out users are sent to `/login` and returned afterwards.
- Read the user with `const { user } = useAuth()`.
- Call the API through `apiClient`. It sends the token automatically, and a 401 logs the user out.
- Show errors with `getErrorMessage(err)` / `getFieldErrors(err)` from `api/errors.ts`, and loading with `<Spinner />`.

## Configuration

| Variable                 | Where    | Default                 | Purpose                               |
|--------------------------|----------|-------------------------|---------------------------------------|
| `SPRING_PROFILES_ACTIVE` | backend  | `dev`                   | `dev` (local PostgreSQL), `prod`, or `test` (H2) |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | backend | dev: local defaults; prod: required | PostgreSQL connection |
| `CORS_ALLOWED_ORIGINS`   | backend  | `http://localhost:5173` | Comma-separated allowed origins       |
| `PORT`                   | backend  | `8080`                  | Server port                           |
| `JWT_SECRET`             | backend  | dev/test: local default; prod: required | Token signing key, 32+ characters |
| `JWT_EXPIRATION_MINUTES` | backend  | `60`                    | How long a login token stays valid    |
| `VITE_API_BASE_URL`      | frontend | `/api`                  | API base URL for deployed builds      |
