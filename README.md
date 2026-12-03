<p align="center"><img src="docs/logo.png" alt="Rugby Score Tracker" width="220"></p>

# Rugby Score Tracker

Web application for following the **French Top 14** (2026-27 season): fixtures, results, team rosters and a **standings table computed automatically** from match results with the official bonus-point rules.
Competitions are modelled generically, so the same API can later cover the **2027 Rugby World Cup** (different bonus rules) without any schema change.

Course project for *Advanced Java Programming* and *Angular* (PPKE ITK, 2026):

- **backend** (this folder): Spring Boot REST API, PostgreSQL, Flyway;
- **frontend** (`frontend/`): Angular 22 single-page application using this API - see [`frontend/README.md`](frontend/README.md).

## Tech stack

| | |
| --- | --- |
| Language | Java 25 |
| Framework | Spring Boot 4.1 (Web MVC, Data JPA, Security, Validation, Actuator) |
| Database | PostgreSQL 17 (Docker Compose) + pgAdmin |
| DB versioning | Flyway (schema + initial data) |
| Build | Maven (wrapper included) |
| Documentation | springdoc-openapi (Swagger UI) |
| PDF | OpenPDF |
| Frontend | Angular 22 (standalone components, signals, HttpClient, Router) |
| Tests | JUnit 5, Mockito, MockMvc, Spring Security Test |

## How to run

### Prerequisites

- **JDK 25** (`java -version` must show 25)
- **Docker Desktop** running

### 1. Start the database

```bash
docker compose up -d
```

This starts PostgreSQL on port `5432` and pgAdmin on <http://localhost:15432> (`admin@pgadmin.com` / `password`).
To browse the database in pgAdmin, register a server with host `db`, port `5432`, user `rugby`, password `rugby`.

### 2. Start the application

```bash
./mvnw spring-boot:run        # Linux / macOS
.\mvnw.cmd spring-boot:run    # Windows
```

At start-up Flyway creates the 7 tables and inserts all the initial data (migrations `V1` to `V5`). The API runs on <http://localhost:8080>.

> If `java -version` shows an older JDK in your terminal, point `JAVA_HOME` to a JDK 25 for that terminal, e.g. on Windows:
> `$env:JAVA_HOME="C:\path\to\jdk-25"; $env:Path="$env:JAVA_HOME\bin;$env:Path"`

### 3. Try it

- **Swagger UI:** <http://localhost:8080/swagger-ui.html> - click **Authorize** and log in with one of the accounts below.
- **Postman:** import `docs/rugby-score-tracker.postman_collection.json` (collection-level Basic Auth).

| Username | Password | Role |
| --- | --- | --- |
| `admin` | `admin123` | ADMIN |
| `user` | `user123` | USER (already follows Stade Toulousain) |

New USER accounts can be created with `POST /api/auth/register`.

### 4. Start the frontend (optional)

Requires Node.js 22 or 24.

```bash
cd frontend
npm install
npx ng serve     # http://localhost:4200
```

### 5. Run the tests

```bash
./mvnw test     # Docker must be running: the integration tests use the real database
```

## Features

- **Matches - full CRUD** with validation (different teams, scores required for a finished match, no negative scores).
- **Paginated and sorted match list**: `?page=0&limit=10&sort=kickoff,desc`, optional filters `competitionId` and `round`.
- **Standings** computed on every request from finished matches - never stored, always up to date.
- **Non-JSON resources:** standings as **PDF** (competition and team logos, qualification / relegation zones, legend), team and competition logos as **PNG**.
- **Teams and rosters** (639 real players of the 2026-27 squads).
- **Accounts:** registration, `/me`, favourite teams and a personal "my matches" feed.
- **Security:** HTTP Basic authentication, BCrypt password hashes, roles `USER` and `ADMIN`.
- **Uniform JSON errors** (`400`, `401`, `403`, `404`, `409`) via a global exception handler.

### Standings rules

Win 4, draw 2, loss 0, plus bonus points depending on the competition's `bonus_rule`:

| Rule | Offensive bonus (+1) | Defensive bonus (+1) |
| --- | --- | --- |
| `LNR` (Top 14) | 3 tries more than the opponent | lost by 5 points or fewer |
| `WORLD_RUGBY` (World Cup) | 4 tries or more | lost by 7 points or fewer |

Ranking: points, then points difference. See `docs/standings-rules.png`.

## API

| Method | Endpoint | Role | Description |
| --- | --- | --- | --- |
| POST | `/api/auth/register` | public | Create a USER account |
| GET | `/api/auth/me` | USER | Current user, role and favourite teams |
| GET | `/api/matches` | USER | Paginated, sorted, filtered list of matches |
| GET | `/api/matches/{id}` | USER | Match details |
| POST | `/api/matches` | ADMIN | Create a match |
| PUT | `/api/matches/{id}` | ADMIN | Update a match / enter the score |
| DELETE | `/api/matches/{id}` | ADMIN | Delete a match |
| GET | `/api/competitions` | USER | Competitions |
| GET | `/api/competitions/{id}/standings` | USER | Standings (JSON) |
| GET | `/api/competitions/{id}/standings.pdf` | USER | Standings (**PDF**) |
| GET | `/api/competitions/{id}/logo` | USER | Competition logo (**PNG**) |
| GET | `/api/teams` | USER | Teams |
| GET | `/api/teams/{id}` | USER | Team details |
| POST | `/api/teams` | ADMIN | Create a team |
| PUT | `/api/teams/{id}` | ADMIN | Update a team |
| DELETE | `/api/teams/{id}` | ADMIN | Delete a team (409 if it still has matches) |
| GET | `/api/teams/{id}/players` | USER | Team roster |
| GET | `/api/teams/{id}/logo` | USER | Team logo (**PNG**) |
| GET | `/api/users/me/favorites` | USER | My favourite teams |
| POST | `/api/users/me/favorites/{teamId}` | USER | Follow a team |
| DELETE | `/api/users/me/favorites/{teamId}` | USER | Unfollow a team |
| GET | `/api/users/me/matches` | USER | Matches of my favourite teams |

22 endpoints in total. "USER" means any logged-in account (USER or ADMIN). Full, always up-to-date documentation: Swagger UI.

Example:

```bash
curl -u user:user123 "http://localhost:8080/api/matches?limit=2&sort=kickoff,desc"
curl -u user:user123 http://localhost:8080/api/competitions/1/standings.pdf -o standings.pdf
```

## Data model

![Entity-relationship diagram](docs/er-diagram.png)

| Table | JPA entity | Foreign keys |
| --- | --- | --- |
| `app_user` | `AppUser` | - |
| `team` | `Team` | - |
| `player` | `Player` | `team_id` |
| `competition` | `Competition` | - |
| `competition_team` | join table of `Competition.teams` | `competition_id`, `team_id` |
| `match` | `Match` | `competition_id`, `home_team_id`, `away_team_id` |
| `favorite_team` | join table of `AppUser.favoriteTeams` | `user_id`, `team_id` |

Flyway migrations (`src/main/resources/db/migration`):

| File | Content |
| --- | --- |
| `V1__create_schema.sql` | 7 tables, keys and check constraints |
| `V2__seed_top14.sql` | Top 14 2026-27 competition and its 14 clubs |
| `V3__seed_users.sql` | `admin` and `user` accounts (BCrypt hashes) |
| `V4__seed_matches.sql` | **Invented** demo fixtures and scores (not real results) |
| `V5__seed_players.sql` | 2026-27 squads exported from the official Top 14 website |

## Logos

Logos are plain PNG files read at runtime (a default shield is used when a file is missing):

| File | Used for |
| --- | --- |
| `src/main/resources/images/logos/{teamId}.png` | team logo (ids 1 to 14, see `V2__seed_top14.sql`) |
| `src/main/resources/images/competitions/{competitionId}.png` | competition logo (1 = Top 14) |
| `src/main/resources/images/default-logo.png` | fallback |

Files must be real PNG images (OpenPDF cannot read WEBP or SVG).

## Project structure

```
src/main/java/org/ppke/itk/rugbyscoretracker
├── config/       SecurityConfig (rules per role, CORS for Angular), OpenApiConfig
├── controller/   REST endpoints (HTTP only)
├── service/      business logic: MatchService, StandingsService, PdfService, TeamService, UserService
├── repository/   Spring Data JPA repositories
├── domain/       JPA entities and enums
├── dto/          what the API receives and returns (never the entities)
├── exception/    custom exceptions + GlobalExceptionHandler
└── security/     AppUserDetailsService (login against the app_user table)
```

## Tests

| Test class | Type | What it checks |
| --- | --- | --- |
| `StandingsServiceTest` | Unit (JUnit 5 + Mockito) | Points per match for both bonus rules, and the full table with mocked repositories |
| `MatchControllerTest` | Integration (MockMvc, real DB) | 401 without login, 403 for USER on POST, 201 for ADMIN, pagination and sorting |
| `RugbyScoreTrackerApplicationTests` | Smoke test | The application context starts |

## Documentation

- `README.md` - this file
- Swagger UI / OpenAPI: <http://localhost:8080/swagger-ui.html>, <http://localhost:8080/v3/api-docs>
- `docs/er-diagram.png` - UML / entity-relationship diagram
- `docs/sequence-enter-score.png` - sequence diagram: an admin enters a score
- `docs/standings-rules.png` - how points are computed
- `docs/rugby-score-tracker.postman_collection.json` - Postman collection

## Use of AI

This project was built with the help of an AI assistant: **Claude (Anthropic)**, used as a chat assistant.
It was used to:

- draft and structure the project specification and produce the diagrams;
- generate a first version of the code (Flyway migrations, entities, services, controllers, tests, PDF layout, Angular frontend), which I then integrated, ran, tested and adjusted;
- help with environment issues (JDK version, Maven, IntelliJ, Docker) and explain Spring concepts.

No autonomous coding agent was given access to the repository: every change was copied, compiled, run and tested by me. I reviewed the whole code base and can explain every part of it.
