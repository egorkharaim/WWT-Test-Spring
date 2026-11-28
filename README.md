# WinWin.travel backend test task

Two Spring Boot applications and PostgreSQL. `auth-api` registers users, issues one-hour HS256 JWTs, calls `data-api`, and records successful transformations. `data-api` transforms text to uppercase and requires a shared internal header.

## Requirements

- Java 21 and Docker with Docker Compose
- Maven is optional: both services include Maven Wrapper (`mvnw`)

## Run

From the repository root:

1. Copy `.env.example` to `.env` and replace every placeholder with your own values. `JWT_SECRET` must be at least 32 UTF-8 bytes. `.env` is excluded from Git.
2. Build both applications:

   ```sh
   ./auth-api/mvnw -f auth-api/pom.xml clean package -DskipTests
   ./data-api/mvnw -f data-api/pom.xml clean package -DskipTests
   ```

3. Start the three containers:

   ```sh
   docker compose up -d --build
   docker compose ps
   ```

The API ports are bound to the host loopback interface: `auth-api` at `localhost:8080` and `data-api` at `localhost:8081`. PostgreSQL is exposed at `localhost:5432` for local inspection. Inside Compose, `auth-api` uses `http://data-api:8081` and `jdbc:postgresql://postgres:5432/mini_test`.

## Try the API

Register (201 Created):

```sh
curl -i -X POST http://localhost:8080/api/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"email":"a@a.com","password":"pass123"}'
```

Login (200 OK, JSON containing `token`):

```sh
curl -i -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"a@a.com","password":"pass123"}'
```

Copy the token from the login response into the next command (200 OK, `{"result":"HELLO"}`):

```sh
curl -i -X POST http://localhost:8080/api/process \
  -H 'Content-Type: application/json' \
  -H 'Authorization: Bearer PASTE_TOKEN_HERE' \
  -d '{"text":"hello"}'
```

`/api/process` without a valid JWT returns 401. Registering the same email twice returns 409. Blank input returns 400. Requests to `data-api` without the correct shared token return 403:

```sh
curl -i -X POST http://localhost:8081/api/transform \
  -H 'Content-Type: application/json' \
  -d '{"text":"hello"}'
```

Inspect saved records without displaying password hashes or internal secrets:

```sh
docker compose exec postgres psql -U wwt_app -d mini_test \
  -c 'SELECT user_id, input_text, output_text, created_at FROM processing_log;'
```

If you changed `POSTGRES_USER` in `.env`, replace `wwt_app` in the inspection command. Logs are saved only after `data-api` responds successfully. The database uses a named Docker volume; `docker compose down` stops the services, while `docker compose down -v` also deletes the local database data.

## Configuration

| Variable | Used by | Purpose |
| --- | --- | --- |
| `POSTGRES_USER`, `POSTGRES_PASSWORD` | PostgreSQL, auth-api | Database credentials |
| `POSTGRES_URL` | auth-api | JDBC URL (set by Compose) |
| `JWT_SECRET` | auth-api | HS256 signing key |
| `INTERNAL_TOKEN` | both APIs | Shared `X-Internal-Token` value |
| `DATA_API_URL` | auth-api | Service B base URL |

For this small exercise, Hibernate `ddl-auto=update` creates `users` and `processing_log` on startup. Service B does not access the database. It checks a shared header, which is suitable for the requested simple internal check; its exposed localhost port still allows direct local requests with a known token.
