# Academy Backend – Java Spring Boot

## Prerequisites

| Tool | Version | Download |
|------|---------|----------|
| Java JDK | 17+ | https://adoptium.net |
| Maven | 3.9+ | https://maven.apache.org |

> After installing, restart your terminal and confirm with:
> ```
> java --version
> mvn --version
> ```

---

## Running the backend

```powershell
cd "D:\work\repo\personal\advanced_programming\project"
mvn spring-boot:run
```

The server starts on **port 6001** (or whatever `PORT` env var says).

---

## Environment variables

All values are pre-filled in `src/main/resources/application.properties` with defaults from your original `.env`.  
To override at runtime pass them as env vars before the command:

```powershell
$env:JWT_SECRET = "a_proper_secret_at_least_32_chars_long"
mvn spring-boot:run
```

| Property key | Default value |
|---|---|
| `PORT` | `6001` |
| `DATABASE_URL` | `https://dmxkhgxnlcubwabzmhdn.supabase.co` |
| `DATABASE_KEY` | *(anon key already set)* |
| `JWT_SECRET` | `your_jwt_secret_is_empty` ← **change this!** |
| `EMAIL_TOKEN` | *(mailtrap key already set)* |
| `SENDER` | `hello@ravshan.site` |
| `CLIENT_URL` | `http://localhost:4001` |

> ⚠️ `JWT_SECRET` must be **at least 32 characters** for HMAC-SHA-256. The current placeholder is padded automatically but you should set a real secret for security.

---

## Package structure

```
src/main/java/com/app/backend/
├── BackendApplication.java          ← Spring Boot entry point
│
├── model/                           ← Domain objects
│   ├── BaseEntity.java              ← abstract superclass (INHERITANCE)
│   ├── User.java                    ← extends BaseEntity
│   └── Exercise.java                ← extends BaseEntity
│
├── exception/                       ← Custom exception hierarchy (IO & EXCEPTION HANDLING)
│   ├── AppException.java            ← base runtime exception
│   ├── UserNotFoundException.java   ← extends AppException (404)
│   ├── ExerciseNotFoundException.java
│   ├── InvalidTokenException.java
│   ├── UnauthorizedException.java
│   └── GlobalExceptionHandler.java  ← @RestControllerAdvice, catches all
│
├── service/                         ← Interfaces + abstract base (INTERFACES & ABSTRACT CLASSES)
│   ├── AuthService.java             ← interface
│   ├── ExerciseService.java         ← interface
│   ├── GameService.java             ← interface
│   ├── UserService.java             ← interface
│   ├── UserExerciseService.java     ← interface
│   ├── EmailService.java            ← interface
│   ├── AbstractBaseService.java     ← abstract class (shared logger)
│   ├── AbstractEmailTemplate.java   ← abstract class (template method pattern)
│   └── impl/
│       ├── AuthServiceImpl.java     ← implements AuthService, extends AbstractBaseService (POLYMORPHISM)
│       ├── ExerciseServiceImpl.java
│       ├── GameServiceImpl.java
│       ├── UserServiceImpl.java
│       ├── UserExerciseServiceImpl.java
│       ├── AdminServiceImpl.java
│       └── MailtrapEmailService.java ← implements EmailService
│
├── controller/                      ← REST layer
│   ├── AuthController.java          → /api/auth/**
│   ├── ExerciseController.java      → /api/exercises/**, /api/maps
│   ├── GameController.java          → /api/games/**
│   ├── UserController.java          → /api/user/**
│   ├── UserExerciseController.java  → /api/user/exercises/**
│   ├── UserProgressController.java  → /api/user/unlocked/**, subscribed
│   └── AdminController.java         → /api/admin/**
│
├── supabase/
│   └── SupabaseClient.java          ← PostgREST HTTP client (fluent builder)
│
├── filter/
│   └── JwtAuthFilter.java           ← JWT cookie → Spring SecurityContext
│
├── config/
│   ├── AppConfig.java               ← RestTemplate, ObjectMapper, BCrypt beans
│   └── SecurityConfig.java          ← CORS, filter chain, public routes
│
└── util/
    ├── JwtUtil.java                 ← sign / verify JWT
    ├── HashUtil.java                ← SHA-256 for tokens
    └── ApplicationLogger.java       ← file-based logger (IO THEME)
```

---

## OOP Themes demonstrated

### 1. Inheritance
- `BaseEntity` → `User`, `Exercise` — shared `id`, `createdAt`, `updatedAt` + abstract `describe()`
- `AbstractBaseService` → all `*ServiceImpl` classes — shared `logger` helpers
- `MailtrapEmailService` extends `AbstractBaseService`

### 2. Polymorphism
- Spring injects `AuthService` (interface) wherever `AuthController` needs it → runtime dispatch to `AuthServiceImpl`
- `describe()` is overridden in `User` and `Exercise` with different behaviour
- `AbstractEmailTemplate.buildHtml()` is overridden by anonymous inner classes in `MailtrapEmailService`

### 3. Abstract Classes
- `BaseEntity` — cannot be instantiated, enforces `describe()` contract
- `AbstractBaseService` — common logger setup, subclasses inherit `logInfo/logWarn/logError`
- `AbstractEmailTemplate` — common `wrap()` layout helper, `buildHtml()` is abstract

### 4. Interfaces
- `AuthService`, `ExerciseService`, `GameService`, `UserService`, `UserExerciseService`, `EmailService`
- Decouples controllers from implementations (Dependency Inversion Principle)
- Any service can be swapped (e.g. a different email provider) without touching controllers

### 5. IO and Exception Handling
- `ApplicationLogger` — writes log lines to `logs/academy-YYYY-MM-DD.log` using `BufferedWriter` + `FileWriter` (java.io)
- Custom exception hierarchy: `AppException` → `UserNotFoundException`, `ExerciseNotFoundException`, `InvalidTokenException`, `UnauthorizedException`
- `GlobalExceptionHandler` with `@RestControllerAdvice` — single place that maps exceptions to HTTP responses
- All service methods propagate exceptions upward rather than swallowing them; the global handler catches and formats them

---

## API Endpoints (identical to Node.js backend)

### Auth — `/api/auth`
| Method | Path | Auth |
|--------|------|------|
| POST | `/signup` | public |
| POST | `/login` | public |
| POST | `/logout` | public |
| POST | `/forgot-password` | public |
| POST | `/reset-password/{token}` | public |
| POST | `/email-verification/{token}` | public |
| POST | `/verify-email` | public |
| GET | `/get-user` | 🔒 |
| GET | `/profile` | 🔒 |
| GET | `/device-info` | 🔒 |

### Exercises — `/api`
| Method | Path | Auth |
|--------|------|------|
| GET | `/exercises` | public |
| GET | `/exercises/{slug}` | public |
| GET | `/exercises/test-case/{slug}` | public |
| GET | `/exercises/signature/{slug}` | public |
| GET | `/exercises/get-exercise-languages/{slug}` | public |
| GET | `/exercises/initial-code/{slug}?language_id=X` | 🔒 |
| GET | `/exercises/maps` | public |
| GET | `/maps` | public |
| POST | `/exercises/record-exercise-event/{slug}` | 🔒 |
| POST | `/exercises/create` | 🔒 |

### Games — `/api`
| Method | Path | Auth |
|--------|------|------|
| GET | `/games` | public |
| GET | `/games/slug/{slug}` | public |
| GET | `/games/score/leaderboard` | 🔒 |
| GET | `/games/find/score` | 🔒 |
| GET | `/user/balance` | 🔒 |
| POST | `/games/score` | 🔒 |
| POST | `/games/set/score` | 🔒 |

### User — `/api/user`
| Method | Path | Auth |
|--------|------|------|
| PATCH | `/update` | 🔒 |
| PATCH | `/buy/map` | 🔒 |
| GET | `/subscribed/maps` | 🔒 |
| POST | `/top-up/balance` | 🔒 |
| GET | `/unlocked/exercises` | 🔒 |
| GET | `/user/subscribed/maps` | 🔒 |

### User Exercises — `/api/user/exercises`
| Method | Path | Auth |
|--------|------|------|
| GET | `/get-user-code/{slug}` | 🔒 |
| GET | `/get-user-exercises-completed` | 🔒 |
| POST | `/save-user-code/{slug}` | 🔒 |
| POST | `/set-exercise-user-status/{slug}` | 🔒 |
| POST | `/set-exercise-user-viewed/{slug}` | 🔒 |
| POST | `/set-exercise-user-completed/{slug}` | 🔒 |

### Admin — `/api/admin`
| Method | Path |
|--------|------|
| GET | `/exercises` |
| GET | `/maps` |
| GET | `/map/{mapId}/exercises` |
| POST | `/map/{mapId}/exercise/{exerciseId}` |
| DELETE | `/map/{mapId}/exercise/{exerciseId}` |
| PATCH | `/exercise/{exerciseId}/status` |
| PATCH | `/exercise/{exerciseId}/difficulty` |
| PATCH | `/exercise/{exerciseId}` |
| PATCH | `/exercise/{exerciseId}/xp` |

---

## Frontend (Next.js) — no changes needed

The Java backend is a **drop-in replacement** for the Node.js backend:
- Same port (`6001`)
- Same URL prefixes (`/api/auth`, `/api/exercises`, etc.)
- Same JSON envelope `{ data: ..., error: null }` / `{ data: null, error: { code, message } }`
- Same JWT cookie name (`jwt`)

Just start the Java backend instead of `npx ts-node server.ts`.

---

## Build a runnable JAR

```powershell
mvn clean package -DskipTests
java -jar target/backend-0.0.1-SNAPSHOT.jar
```
