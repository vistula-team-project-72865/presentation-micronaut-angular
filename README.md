# Building a Full-Stack Library Catalogue with Micronaut and Angular

**Team Project – IT · Vistula University · Technical presentation (advanced track, ≥ 120 min)**

Combined topics **A13 – Micronaut: Building a Java REST Application** (student 72865) and **B06 – Angular Fundamentals** (student 73586).

## Authors and contributions

| Student ID | GitHub | Responsible for |
|---|---|---|
| **72865** (Maist) | [vistula-team-project-72865](https://github.com/vistula-team-project-72865) | Micronaut backend, PostgreSQL schema and Flyway migrations, SQL, loan transaction, backend tests, CI, Docker/Render/Supabase deployment; Micronaut, SQL, testing and deployment parts of the presentation |
| **73586** (Bhavika) | [vistula-team-project-73586](https://github.com/vistula-team-project-73586) | Angular frontend (`examples/frontend`), frontend tests, GitHub Pages deployment; Angular parts of the presentation – added through Pull Requests from her fork |

AI tools were used during development, as allowed by the course rules. The Git history and the Pull Requests show who contributed which part.

## Links

- Repository (72865): https://github.com/vistula-team-project-72865/presentation-micronaut-angular
- Repository (73586): https://github.com/vistula-team-project-73586/presentation-micronaut-angular
- YouTube recording: **TODO**
- PowerPoint with speaker notes: **TODO** (`presentation.pptx`)
- Hosted frontend (GitHub Pages): **TODO**
- Hosted backend API (Render): **TODO**

## Status

| Part | Folder | Status |
|---|---|---|
| Backend REST API (Micronaut) | [`examples/backend`](examples/backend) | done – 19 integration tests on PostgreSQL |
| Database schema and SQL examples | [`examples/database`](examples/database) | done |
| Frontend (Angular) | `examples/frontend` | in progress – Pull Requests from student 73586 |
| Presentation, screenshots | `presentation.pptx`, `doc/` | after the frontend is merged |

## Application

A **library catalogue**: authors, books and loans.

- list, search and filter books (title, genre, author, availability – combinable)
- create, edit, delete books and authors; list the books of an author
- borrow a copy (**transaction**: `available_copies − 1` + new loan) and return it
- statistics per genre calculated by PostgreSQL (`GROUP BY`, `FILTER`)
- field-level validation errors (400), not found (404), business conflicts (409) in one JSON format

![Architecture](doc/architecture.png)

## Running the backend

Requirements: JDK 21, Docker (PostgreSQL for tests and local development is started automatically by Micronaut Test Resources).

```bash
cd examples/backend
./mvnw verify                                   # build + 19 tests
./mvnw mn:run -Dmicronaut.environments=dev      # http://localhost:8080
curl http://localhost:8080/api/info
```

> **Docker 29+**: if tests fail with `client version 1.32 is too old`, run `echo "api.version=1.44" > ~/.docker-java.properties`.

Without Docker, set `DATASOURCES_DEFAULT_URL`, `DATASOURCES_DEFAULT_USERNAME`, `DATASOURCES_DEFAULT_PASSWORD` to any PostgreSQL (see [`.env.example`](examples/backend/.env.example)). Never commit real credentials.

## REST API (contract for the frontend)

Base URL locally: `http://localhost:8080`. CORS allows `http://localhost:4200` and `https://*.github.io`.

| Method | URL | Body | Success | Errors |
|---|---|---|---|---|
| GET | `/api/books?title=&genre=&authorId=&available=` | – | 200 `BookView[]` | 400 invalid parameter |
| GET | `/api/books/{id}` | – | 200 `BookView` | 404 |
| POST | `/api/books` | `BookRequest` | 201 + `Location` | 400 fieldErrors · 409 duplicate ISBN / unknown author |
| PUT | `/api/books/{id}` | `BookRequest` | 200 `BookView` | 400 · 404 · 409 |
| DELETE | `/api/books/{id}` | – | 204 | 404 · 409 book has loans |
| GET, POST | `/api/authors` | `AuthorRequest` (POST) | 200 `AuthorView[]` / 201 | 400 |
| GET, PUT, DELETE | `/api/authors/{id}` | `AuthorRequest` (PUT) | 200 / 200 / 204 | 404 · 409 author has books |
| GET | `/api/authors/{id}/books` | – | 200 `BookView[]` (oldest first) | 404 |
| GET | `/api/loans` | – | 200 `LoanView[]` (active loans) | |
| POST | `/api/books/{id}/loans` | `{"borrowerName":"Anna"}` | 201 `LoanView` | 400 · 404 · 409 no copies |
| PUT | `/api/loans/{id}/return` | – | 200 `LoanView` | 404 · 409 already returned |
| GET | `/api/stats/genres` | – | 200 `GenreStats[]` | |
| GET | `/api/info`, `/health` | – | 200 | |

JSON shapes:

```text
BookView      {id, title, isbn, publicationYear|null, genre, availableCopies, authorId, authorName}
BookRequest   {title, isbn, publicationYear|null, genre, availableCopies, authorId}
AuthorView    {id, name, country|null, birthYear|null, bookCount}
AuthorRequest {name, country|null, birthYear|null}
LoanView      {id, bookId, bookTitle, borrowerName, borrowedAt, returnedAt|null}
GenreStats    {genre, bookCount, availableCopies, unavailableTitles}
ApiError      {status, error, message, path, timestamp, fieldErrors|null}
Genre         NOVEL | HISTORICAL | SCIENCE_FICTION | ADVENTURE | POETRY | NON_FICTION
```

Example:

```bash
curl "http://localhost:8080/api/books?genre=HISTORICAL"
curl -i -X POST http://localhost:8080/api/books -H "Content-Type: application/json" \
  -d '{"title":"","isbn":"abc","genre":"NOVEL","availableCopies":-1,"authorId":1}'
# 400 {"status":400,"error":"Bad Request","message":"Validation failed",...,
#      "fieldErrors":{"title":"title is required","isbn":"isbn must contain 10-17 digits or dashes",...}}
```

## Database

`authors 1 ──< books 1 ──< loans`, created by Flyway migrations V1–V3 (demo data: public-domain books, no personal data).
Practical SQL examples: [`examples/database/queries.sql`](examples/database/queries.sql).

![Database schema](doc/database-schema.png)

## Deployment (backend)

Render web service (Docker, root directory `examples/backend`, health check `/health`) with the database in a separate
`library` schema of a Supabase project – environment variables:
`DATASOURCES_DEFAULT_URL=jdbc:postgresql://aws-0-eu-central-1.pooler.supabase.com:5432/postgres?sslmode=require&currentSchema=library`,
`DATASOURCES_DEFAULT_USERNAME=postgres.<project-ref>`, `DATASOURCES_DEFAULT_PASSWORD`, `DB_SCHEMA=library`.
Flyway creates the schema, tables and demo data on the first start.

## References

Micronaut https://docs.micronaut.io · Micronaut Data https://micronaut-projects.github.io/micronaut-data/latest/guide/ ·
PostgreSQL 17 https://www.postgresql.org/docs/17/ · Flyway https://documentation.red-gate.com/flyway ·
Testcontainers https://java.testcontainers.org · Render https://render.com/docs · Supabase https://supabase.com/docs
