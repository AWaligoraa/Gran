# Grań

Tatra mountain trail catalog: difficulty filters, trail details, cruxes with YouTube clips, and links to external tourist maps. Static HTML/JS frontend with a Spring Boot API backend.

## Stack

- Java 21, Spring Boot 4
- Spring Data JPA, Validation, Security
- PostgreSQL + Flyway
- Docker Compose (Postgres started with the app)

## Run

Requires Java 21 and Docker.

```bash
./mvnw spring-boot:run
```

App: [http://localhost:8080/](http://localhost:8080/)

Spring Boot starts Postgres from `compose.yaml` automatically.

## Roles

| Account | Password | Access |
|---|---|---|
| `admin@gran.pl` | `admin123` | browse + add / edit / delete trails and cruxes |
| `user@gran.pl` | `user123` | browse only |

Registration (`/register`) creates a `USER` account.

## Pages

| URL | Description |
|---|---|
| `/` | landing page |
| `/trails` | catalog with dual-range filters |
| `/trails/{id}` | trail details (+ crux admin tools) |
| `/trails/new`, `/trails/{id}/edit` | trail forms (ADMIN) |
| `/cruxes/{id}` | crux details + YouTube embed |
| `/login`, `/register` | login / registration |

## Features

- Catalog filters: distance, technical difficulty, exposure, condition
- Distance is **round-trip** (or a loop) from the parking / real start (e.g. Palenica, Kuźnice), not just the final ridge segment
- Trail variants share one hero photo when they lead to the same destination
- Admin can manage trails and cruxes from the UI
- Session login via Spring Security

## API (summary)

**Public (GET)**

- `GET /api/trails` — list (query filters: min/max distance, technical, exposure, condition)
- `GET /api/trails/{id}` — trail + cruxes
- `GET /api/cruxes/{id}` — crux
- `GET /api/me` — current session

**Auth**

- `POST /api/auth/register` — register as USER
- `POST /login` / `POST /logout` — Spring Security form login

**ADMIN**

- `POST` / `PUT` / `DELETE` `/api/trails...` — trail CRUD
- `POST /api/trails/{id}/cruxes` — create crux
- `PUT /api/cruxes/{id}` — update crux
- `DELETE /api/cruxes/{id}` — delete crux

## Database

Schema and seeds come from Flyway (`src/main/resources/db/migration`):

- `V1` — trails
- `V2` — cruxes
- `V3` — `youtube_id`
- `V4`–`V5` — `map_url`
- `V6` — `app_user` (`USER` / `ADMIN`)
- `V7` — more trails and parking-based variants (round-trip distances)

Do not edit applied migrations — add a new `Vn` instead.

## Layout

```text
src/main/java/pl/gran/gran/
  config/     SecurityConfig
  trail/      trails & cruxes (entities, repos, controllers)
  user/       accounts, registration, admin/user seed
src/main/resources/
  static/     HTML / CSS / JS / images
  db/migration/
```
