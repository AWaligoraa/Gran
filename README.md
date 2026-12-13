# Grań

Tatra mountain trail catalog: difficulty filters, trail details with descriptions, elevation profiles, on-page satellite maps from GPX, and cruxes with photos/YouTube clips. Static HTML/JS frontend with a Spring Boot API backend.

## Stack

- Java 21, Spring Boot 4
- Spring Data JPA, Validation, Security
- PostgreSQL + Flyway
- Docker Compose (Postgres started with the app)
- Leaflet (vendored) for trail maps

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
| `admin@gran.pl` | `admin123` | browse + trail/crux CRUD; media publishes immediately |
| `user@gran.pl` | `user123` | browse + submit crux photo/clip (awaits admin approve) |

Registration (`/register`) creates a `USER` account.

## Pages

| URL | Description |
|---|---|
| `/` | landing page |
| `/trails` | catalog with dual-range filters |
| `/trails/{id}` | trail details, description, elevation profile, GPX map |
| `/trails/new`, `/trails/{id}/edit` | trail forms (ADMIN) |
| `/cruxes/{id}` | crux details, media gallery, contribute form |
| `/admin/media` | pending UGC moderation (ADMIN) |
| `/login`, `/register` | login / registration |

## Features

- Catalog filters: distance, technical difficulty, exposure, condition
- Distance is **round-trip** (or a loop) from the parking / real start (e.g. Palenica, Kuźnice), not just the final ridge segment
- Trail variants share one hero photo when they lead to the same destination
- Editable trail descriptions (admin)
- Elevation profile chart from seeded `elevation_profile` points (`d` km, `e` m)
- On-page map: GPX track on Esri satellite (OSM toggle), numbered waypoints; loops use merged start/end (`1/N`)
- GPX assets: `static/gpx/{trailId}.gpx` + `{trailId}-waypoints.json`
- Logged-in users submit crux **photo and/or YouTube** (optional start/end seconds); admin auto-approves, users go to pending
- Session login via Spring Security

## API (summary)

**Public (GET)**

- `GET /api/trails` — list (query filters: min/max distance, technical, exposure, condition)
- `GET /api/trails/{id}` — trail + cruxes + elevation profile
- `GET /api/cruxes/{id}` — crux
- `GET /api/cruxes/{id}/media` — approved photos/clips
- `GET /api/me` — current session
- `GET /gpx/**` — GPX tracks and waypoint JSON

**Auth**

- `POST /api/auth/register` — register as USER
- `POST /login` / `POST /logout` — Spring Security form login

**Authenticated**

- `POST /api/cruxes/{id}/media` — multipart: photo and/or YouTube id/link (+ optional start/end)

**ADMIN**

- `POST` / `PUT` / `DELETE` `/api/trails...` — trail CRUD
- `POST /api/trails/{id}/cruxes` — create crux
- `PUT /api/cruxes/{id}` — update crux
- `DELETE /api/cruxes/{id}` — delete crux
- `GET /api/admin/crux-media/pending` — moderation queue
- `POST /api/admin/crux-media/{id}/approve|reject` — moderation actions

## Database

Schema and seeds come from Flyway (`src/main/resources/db/migration`):

- `V1`–`V3` — trails, cruxes, YouTube on crux
- `V4`–`V5` — `map_url` (removed in `V14`)
- `V6` — `app_user` (`USER` / `ADMIN`)
- `V7` — more trails and parking-based variants (round-trip distances)
- `V8`–`V10` — `crux_media` (UGC photo/video, optional photo, clip times)
- `V11`–`V12` — trail `description` + seed copy
- `V13`–`V16` — `elevation_profile`, drop `map_url`, profile seeds / fixes

Do not edit applied migrations — add a new `Vn` instead.

Uploaded files are stored under `uploads/` (gitignored) and served at `/uploads/**`.

## Layout

```text
src/main/java/pl/gran/gran/
  config/       Security, uploads
  controller/   HTTP endpoints
  dto/          request/response records
  model/        JPA entities
  repository/   Spring Data
  service/      business logic
  util/         helpers (e.g. YouTube id normalize)
src/main/resources/
  static/       HTML / CSS / JS / images / gpx / vendor/leaflet
  db/migration/
```
