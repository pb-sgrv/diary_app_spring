# Monthly Diary

A personal journal organized by month. Write a short reflection, rate your mood, and collect the music, books, films, shows, games, places and photos that made the month memorable. Browse years on a timeline and revisit a month through its soundtrack.

![Year timeline and monthly cards with fictional entries](docs/timeline.png)

The interface is in Russian. The screenshots use sample data.

<details>
<summary>Sign-in screen</summary>

![Sign-in form](docs/login.png)

</details>

## Run with Docker Compose

Use Docker with Compose v2. From the repository root, create a local `.env` file with two independent random values. Run `openssl rand -hex 32` twice and use one output per line below, replacing both placeholders.

```dotenv
DB_PASSWORD=<first random value>
JWT_SECRET=<second random value>
```

Run `docker compose up --build` and open [the sign-in page](http://localhost:8080/login). Choose **Зарегистрироваться** to create an account, then **Создать запись** to write your first month. Open **Посмотреть записи** to see the timeline.

- Add `TMDB_TOKEN` and `RAWG_API_KEY` to `.env` for film, series and game search. These features require provider credentials. Other searches use iTunes, Open Library and OpenStreetMap Nominatim and need internet access.
- To change the host port, set `DIARY_PORT` in `.env`. Only the web port is exposed, on loopback.
- `docker compose down` stops the stack. PostgreSQL and photos use separate named volumes. Preserve both when backing up. The database password is initialized on first run.

## Run locally

Use JDK 21 and PostgreSQL 17 with an empty database named `diary_app_db`. By default the app connects as `postgres` on localhost port 5432. Set `DB_URL` and `DB_USERNAME` for a different database or role.

1. Copy [the example](config/application-local.example.yaml) to `config/application-local.yaml` and replace all placeholders. Use a fresh random JWT secret with at least 32 bytes of entropy. Use empty strings for unused provider keys.
2. Alternatively, omit the local file and export `DB_PASSWORD`, `JWT_SECRET`, `TMDB_TOKEN` and `RAWG_API_KEY` in the environment. Maven does not load Compose's `.env` automatically.
3. Run `./mvnw spring-boot:run` from the project root. Use `mvnw.cmd` on Windows. Open [localhost:8080](http://localhost:8080/).

Set `SERVER_PORT` to change the local HTTP port. Photos default to `./data/photos`. To reuse existing photos, set `UPLOAD_DIR` to their original root. Keep it outside the web directory. Never commit personal configuration, uploaded files or database exports.

## Architecture

Java 21 · Spring Boot 3 · Spring Security · Spring Data JPA · PostgreSQL · HTML/CSS/JavaScript

Maven packages `web/` as static resources in the application JAR. Spring serves the UI and JSON API from one origin. Controllers take the account from the authenticated principal. Services handle monthly updates and external search. Repositories persist the entries, while photo files live on disk.

```mermaid
erDiagram
    UserAccount ||--o{ MonthEntry : owns
    UserAccount ||--o{ RefreshToken : has
    MonthEntry ||--o{ MonthPhoto : includes
    MonthEntry ||--o{ MonthSong : includes
    MonthEntry ||--o{ MonthBook : includes
    MonthEntry ||--o{ MonthGame : includes
    MonthEntry ||--o{ MonthMovie : includes
    MonthEntry ||--o{ MonthSeries : includes
    MonthEntry ||--o{ MonthPlace : includes
```

Each account has at most one entry per calendar month. The diagram shows the main relationships. Revoked access tokens are recorded separately.

## API walkthrough

Use a cookie-aware client. Before each write, call `GET /csrf`, retain the cookie and send the returned `token` under the returned `headerName`. The browser client handles this in [diary-fetch.js](web/js/diary-fetch.js).

| Method | Route | Purpose |
| --- | --- | --- |
| POST | `/auth/login` | Send JSON with login and password. Receive HttpOnly access and refresh cookies. |
| POST | `/auth/refresh` | Rotate the refresh token and renew access. |
| GET | `/month-entry/get-all` | List the current user's timeline cards. |
| POST | `/month-entry/create-update` | Send multipart JSON part `entry` and optional files named `photos`. |
| GET | `/month-entry/get?month=2026-05` | Read a month and its private photo URLs. |
| GET | `/uploads/42` | Read a photo owned by the signed-in account. |
| DELETE | `/month-entry/delete?month=2026-05` | Remove an entry and its photos. |

Example JSON part for a new month, with content type `application/json`

```json
{"month":"2026-05","thoughts":"First weekend by the sea","moodRating":9}
```

Updates replace collections. Include existing photo IDs to retain them.

## Tests and deployment

Run `./mvnw test` for service and web-layer tests. They use test doubles for persistence and external APIs. They cover month ownership, updates, CSRF, photo access, TMDB mapping and RAWG search fallback.

The supplied settings target local development. Before hosting, configure HTTPS and secure cookies, replace Hibernate schema updates with versioned migrations, and plan backups for both storage volumes.
