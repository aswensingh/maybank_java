# Favorites Service

A small Spring Boot REST API for saving "favorite" places. It is the backend for
the Place Finder React app — the frontend posts a place here and it gets stored in
the database. There are also place-search endpoints that look up a place by name
through a third-party API — Google Places (New) and OpenStreetMap Nominatim.

## Stack

- **Java 25**, **Spring Boot 3.4**
- **Spring Data JPA** (Hibernate) over **MSSQL**
- **Bean Validation** on request bodies
- **Logback** for request/response logging to a file

## Getting started

### Prerequisites

A local **SQL Server** instance reachable at `localhost:1433`, with:

- **Mixed Mode authentication** enabled (SQL logins, not Windows-only)
- the **TCP/IP** protocol enabled and listening on port **1433**

### 1. Create the database and login

Run this once as a SQL administrator (in SSMS or via `sqlcmd`). It creates the
`TESTDB` database and the login the app uses by default:

```sql
CREATE DATABASE TESTDB;
GO

CREATE LOGIN admin WITH PASSWORD = 'admin@123', CHECK_POLICY = OFF;
GO

USE TESTDB;
CREATE USER admin FOR LOGIN admin;
ALTER ROLE db_owner ADD MEMBER admin;
GO
```

> `CHECK_POLICY = OFF` is required only because `admin@123` contains the login name,
> which SQL Server's password policy would otherwise reject. For anything beyond
> local development, use a stronger password and set `DB_PASSWORD` to match.

The tables are created automatically on startup (`ddl-auto=update`). The database
starts empty — places only appear after you add them through the API.

### 2. Run

```bash
mvn spring-boot:run
```

The app starts on `http://localhost:8081`.

### Configuration

Connection settings live in `src/main/resources/application.properties`. The defaults
below can each be overridden with an environment variable:

| Variable | Default | Purpose |
| --- | --- | --- |
| `DB_HOST` | `localhost` | SQL Server host |
| `DB_PORT` | `1433` | SQL Server port |
| `DB_NAME` | `TESTDB` | Database name |
| `DB_USERNAME` | `admin` | SQL login |
| `DB_PASSWORD` | `admin@123` | SQL login password |
| `GOOGLE_PLACES_API_KEY` | _(baked-in dev key)_ | Google Places API (New) key |

The HTTP port is `8081` (`server.port`); override it with `--server.port=<port>` or the
`SERVER_PORT` environment variable.

## API

| Method | Path | Notes |
| --- | --- | --- |
| POST | `/api/favorites` | Add a favorite |
| GET | `/api/favorites?page=0&size=10` | List favorites, 10 per page — optional `?source` (osm/google) |
| GET | `/api/favorites/ids?source=osm` | Saved place ids for a provider (lightweight; powers the UI's favorite markers) |
| GET | `/api/favorites/{id}` | Get one favorite |
| PUT | `/api/favorites/{id}` | Update a favorite |
| DELETE | `/api/favorites/{id}` | Remove a favorite |
| GET | `/api/places/google?query=...` | Find places — calls the Google Places API (New) |
| GET | `/api/places/osm?query=...` | Look up a place — calls the OpenStreetMap Nominatim API |

A Postman collection is in [`postman/favorites-service.postman_collection.json`](postman/favorites-service.postman_collection.json).

## How it works

The service does two things: **favorites CRUD** (create, list, get, update, delete —
persisted in SQL Server) and **place search** (look up a place by name through a
third-party provider and return a clean, uniform result).

### Request lifecycle

Every request flows through the same one-way chain of layers, each with a single job:

```
HTTP request
    │
    ▼
RequestResponseLoggingFilter   → logs the request (method, URL, body)
    │
    ▼
Controller   → maps the URL + verb, validates the body
    │
    ▼
Service      → business logic, wrapped in a transaction
    │
    ├─► Repository   → MSSQL                       (favorites)
    └─► RestTemplate → Google / OpenStreetMap      (place search)
    │
    ▼
Result mapped to a DTO → filter logs the response → client
```

A controller never touches the database or an external API directly — it delegates to a
service, which owns the logic. Each layer stays small and independently testable.

### Key design decisions

- **Package-by-layer** — `controller` / `service` / `repository` / `model` / `dto` /
  `config` / `filter` / `exception`, so responsibilities are separated and easy to find.
- **Transactions** — writes (`create` / `update` / `delete`) run under `@Transactional`;
  reads (`get` / `list`) under `@Transactional(readOnly = true)`, so a failed write rolls
  back cleanly and reads declare their intent.
- **Pagination** — `GET /api/favorites` is paginated server-side at 10 records per page,
  with an optional `?source=osm|google` so each provider paginates independently.
- **Two map providers** — every favorite carries a `source` (`osm` or `google`); the
  search endpoints mirror that split, so favorites can be shown per provider.
- **Nested third-party calls** — the search endpoints call Google / OpenStreetMap
  server-side through a shared `RestTemplate` (with connect/read timeouts) and reduce each
  provider's verbose response to a small, uniform DTO.
- **Request/response logging** — one `OncePerRequestFilter` logs every call, its response,
  and timing to the console and to `logs/favorites-service.log`.
- **Validation & errors** — request bodies use Bean Validation; a `@RestControllerAdvice`
  turns failures into a consistent `ApiError` JSON shape (`400` for bad input, `404` for a
  missing record).

### Data model

A favorite is one `favorite_places` row (the `FavoritePlace` entity): an auto-generated
`id`, the provider's `placeId` (used to avoid duplicate saves), `source`, `name`,
`address`, `lat` / `lng`, an optional GeoJSON `boundary` (OSM polygons), and a `createdAt`
timestamp set on insert.

## How the requirements map

- **Project structure** — split into `controller`, `service`, `repository`, `model`,
  `dto`, `config`, `filter`, `exception`.
- **Request/response logging** — `RequestResponseLoggingFilter` logs every call to
  the console and to `logs/favorites-service.log`.
- **Database + `@Transactional`** — `FavoriteService` is transactional; reads use
  `@Transactional(readOnly = true)`, writes (create/update/delete) use `@Transactional`.
- **Pagination** — `GET /api/favorites` returns a page of 10.
- **Nested third-party call** — `GET /api/places/google` calls the **Google Places
  API (New)** (`:searchText`) through a `RestTemplate` and maps the result into a clean
  DTO; `GET /api/places/osm` does the same against OpenStreetMap Nominatim.

## Project structure

Standard Maven layout (`src/main/java`, `src/main/resources`, `src/test/java`), organized
**by layer** under one base package, `com.maybank.favorites`:

```
src/main/java/com/maybank/favorites/
  FavoritesApplication.java          entry point (@SpringBootApplication)
  controller/                        REST endpoints — receive requests, return responses
    FavoriteController                 favorites CRUD + pagination
    GooglePlacesController             GET /api/places/google → Google Places
    OpenStreetMapController            GET /api/places/osm    → OpenStreetMap Nominatim
  service/                           business logic + transactions
    FavoriteService                    @Transactional CRUD, dedup by placeId
    GooglePlacesService                calls Google Places, maps to a clean DTO
    OpenStreetMapService               calls Nominatim, maps to a clean DTO
  repository/                        Spring Data JPA
    FavoriteRepository                 CRUD, paging, and a provider filter
  model/                             JPA entity
    FavoritePlace                      maps to the favorite_places table
  dto/                               request/response records + raw 3rd-party shapes
  config/                            RestTemplate bean (timeouts) + CORS
  filter/                            RequestResponseLoggingFilter
  exception/                         ResourceNotFoundException + global handler

src/main/resources/
  application.properties             DB connection, JPA, pagination, API key
  logback-spring.xml                 console + rolling-file logging

src/test/java/com/maybank/favorites/
  FavoritesApplicationTests          context-loads smoke test
  controller/FavoriteControllerTest  MockMvc tests for the favorites API
```

**Why package-by-layer?** Each package has one responsibility, so any piece is easy to
locate — endpoints in `controller`, business rules in `service`, persistence in
`repository`. Dependencies flow one way (`controller → service → repository`), which keeps
the layers loosely coupled and independently testable. For a service this size it's the
conventional, low-overhead choice; package-by-feature would only start to pay off with many
more modules.
