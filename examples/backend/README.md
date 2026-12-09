# Backend – Micronaut 4 REST API

Library catalogue API: Micronaut 4.10.25, Java 21, Netty, Micronaut Data JDBC, PostgreSQL 17, Flyway, Micronaut Serialization, Bean Validation.

## Build, run, test

```bash
./mvnw verify                                   # compile + 16 integration tests (needs Docker)
./mvnw mn:run -Dmicronaut.environments=dev      # http://localhost:8080, SQL logged to the console
./mvnw package && java -jar target/library-api-1.0.0.jar
docker build -t library-api . && docker run -p 8080:8080 --env-file .env library-api
```

- No database configured → **Micronaut Test Resources** starts PostgreSQL in Docker (tests and `mn:run`).
- Any other PostgreSQL → set `DATASOURCES_DEFAULT_URL`, `DATASOURCES_DEFAULT_USERNAME`, `DATASOURCES_DEFAULT_PASSWORD` (see `.env.example`).
- Docker 29+ and `client version 1.32 is too old` → `echo "api.version=1.44" > ~/.docker-java.properties`.

## Configuration

| File | Purpose |
|---|---|
| `application.yml` | shared: port `${PORT:8080}`, CORS, datasource type, Flyway, `app.*` info |
| `application-dev.yml` | logs generated SQL (`io.micronaut.data.query: DEBUG`) |
| `application-test.yml` | used by `@MicronautTest` |
| `application-prod.yml` | small connection pool, CORS only for `https://*.github.io` (set by the Dockerfile) |

## Code map (`src/main/java/com/example/library`)

| Package | Classes |
|---|---|
| `author` | `Author` (entity), `AuthorRequest`, `AuthorView`, `AuthorRepository` (LEFT JOIN + GROUP BY), `AuthorService`, `AuthorController` |
| `book` | `Book`, `Genre`, `BookRequest`, `BookView`, `BookRepository` (derived queries, search with optional filters, atomic stock update, genre stats), `BookService`, `BookController` |
| `loan` | `Loan`, `LoanView`, `BorrowRequest`, `LoanRepository`, `LoanService` (`@Transactional` borrow/return), `LoanController` |
| `stats` | `GenreStats`, `StatsController` |
| `info` | `InfoController` (`/api/info`) |
| `common` | `ApiError`, `NotFoundException`, `ConflictException`, `ApiExceptionHandlers` (400/404/409) |

Migrations: `src/main/resources/db/migration/V1..V3`. Tests: `src/test/java/com/example/library` (declarative `LibraryClient`, API and transaction tests).
