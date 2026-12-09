# Building a Full-Stack Library Catalogue with Micronaut and Angular

**Team Project – IT · Vistula University · Technical presentation (advanced track, ≥ 120 min)**

Combined topics **A13 – Micronaut: Building a Java REST Application** (student 72865) and **B06 – Angular Fundamentals** (student 73586).

## Authors and contributions

| Student ID | GitHub | Responsible for |
|---|---|---|
| **72865** (Maist) | [vistula-team-project-72865](https://github.com/vistula-team-project-72865) | Micronaut backend (`examples/backend`), PostgreSQL schema and Flyway migrations, SQL examples (`examples/database`), loan transaction, 19 backend integration tests, CI (`ci.yml`), Dockerfile and Render/Supabase deployment, full-stack demo workflow, slides; narrates the Micronaut, SQL, testing and deployment parts |
| **73586** (Bhavika) | [vistula-team-project-73586](https://github.com/vistula-team-project-73586) | Angular frontend (`examples/frontend`): API layer, 7 pages, reactive forms, 12 unit tests, GitHub Pages workflow (`frontend-pages.yml`); narrates the Angular parts and the frontend demo |

- Backend: commits by vistula-team-project-72865 on `main` ([commit history](https://github.com/vistula-team-project-72865/presentation-micronaut-angular/commits/main)).
- Frontend: 9 Pull Requests by vistula-team-project-73586, reviewed and merged by 72865:
  - [#1 Angular project setup + API layer](https://github.com/vistula-team-project-72865/presentation-micronaut-angular/pull/1)
  - [#2 Books page with filters and delete](https://github.com/vistula-team-project-72865/presentation-micronaut-angular/pull/2)
  - [#3 Book form (create / edit) with validation](https://github.com/vistula-team-project-72865/presentation-micronaut-angular/pull/3)
  - [#4 Book details + borrow](https://github.com/vistula-team-project-72865/presentation-micronaut-angular/pull/4)
  - [#5 Authors and author's books](https://github.com/vistula-team-project-72865/presentation-micronaut-angular/pull/5)
  - [#6 Active loans with Return](https://github.com/vistula-team-project-72865/presentation-micronaut-angular/pull/6)
  - [#7 Statistics page](https://github.com/vistula-team-project-72865/presentation-micronaut-angular/pull/7)
  - [#8 Unit tests (ng test)](https://github.com/vistula-team-project-72865/presentation-micronaut-angular/pull/8)
  - [#9 GitHub Pages workflow](https://github.com/vistula-team-project-72865/presentation-micronaut-angular/pull/9)

AI tools were used during development, as allowed by the course rules. Each student is responsible for, and can explain, their own part.
Each student keeps a complete copy of this repository on their own course GitHub account.

## Links

- Repository (72865): https://github.com/vistula-team-project-72865/presentation-micronaut-angular
- Repository (73586): https://github.com/vistula-team-project-73586/presentation-micronaut-angular
- YouTube recording (unlisted, 2:06:18): https://youtu.be/79BsKEmZ-Lo
- PowerPoint with full speaker notes: [presentation.pptx](https://github.com/vistula-team-project-72865/presentation-micronaut-angular/blob/main/presentation.pptx) · PDF copy: [presentation.pdf](presentation.pdf)
- Hosted frontend (GitHub Pages): https://vistula-team-project-72865.github.io/presentation-micronaut-angular/
- Hosted backend API (Render, Frankfurt; database on Supabase, schema `library`): https://library-api-72865.onrender.com/api/info — free instance, the first request after inactivity can take ~50 s

## Contents and timestamps

Timestamps of the recording (total 2:06:17). The narration is the full speaker notes read by AI text-to-speech voices (Kokoro TTS; one voice for each student, as allowed by the lecturer); every slide shows which student's part is being read.

| Time | Part | Slides | Speaker |
|---|---|---|---|
| 0:00:00 | Introduction – objectives, application, architecture, stack, contributions | 1–7 | both |
| 0:13:53 | Micronaut fundamentals – compile-time DI, project, beans, configuration, controllers, JSON, validation, errors | 8–19 | 72865 |
| 0:36:24 | SQL and data – schema, Flyway, Micronaut Data, derived queries, @Query, aggregates, transaction | 20–29 | 72865 |
| 0:54:29 | Angular fundamentals – components, signals, services/DI, HttpClient/RxJS, routing, forms, errors | 30–39 | 73586 |
| 1:13:16 | Integration and demo – API contract, running locally, UI demo, API scenarios | 40–53 | both |
| 1:34:49 | Testing and CI – strategy, Test Resources, rollback test, Angular tests, GitHub Actions | 54–60 | both |
| 1:46:13 | Deployment – Docker, Render, Supabase, GitHub Pages | 61–64 | both |
| 1:52:37 | Comparison and limitations – Micronaut vs Spring Boot, trade-offs, limitations, troubleshooting | 65–69 | both |
| 2:00:29 | Summary – takeaways, reproduction, references | 70–74 | both |

## Status

| Part | Folder | Verification |
|---|---|---|
| Backend REST API (Micronaut) | [`examples/backend`](examples/backend) | 19 integration tests on PostgreSQL – `ci.yml` |
| Database schema and SQL examples | [`examples/database`](examples/database) | Flyway V1–V3, `queries.sql` run in the demo workflow |
| Frontend (Angular) | [`examples/frontend`](examples/frontend) | 12 unit tests – `frontend-pages.yml` |
| Full-stack demo + screenshots | [`doc/screenshots`](doc/screenshots) | `demo-screenshots.yml` (Playwright) |
| Hosted deployment | Render + Supabase + GitHub Pages | `/health` UP, `/api/books` returns the 9 demo books |
| Presentation | `presentation.pptx`, `presentation.pdf` | 74 slides, full speaker notes |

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
./mvnw verify                                   # build + 19 tests (needs Docker)
./mvnw mn:run -Dmicronaut.environments=dev      # http://localhost:8080
curl http://localhost:8080/api/info
```

> **Docker 29+**: if tests fail with `client version 1.32 is too old`, run `echo "api.version=1.44" > ~/.docker-java.properties`.

Without Docker, set `DATASOURCES_DEFAULT_URL`, `DATASOURCES_DEFAULT_USERNAME`, `DATASOURCES_DEFAULT_PASSWORD` to any PostgreSQL (see [`.env.example`](examples/backend/.env.example)). Never commit real credentials.

## Running the frontend

Requirements: Node.js 22.

```bash
cd examples/frontend
npm ci
npx ng test --watch=false      # 12 unit tests (Vitest)
npx ng serve                   # http://localhost:4200 – uses the backend on http://localhost:8080
```

The production API URL is in `examples/frontend/src/environments/environment.ts`.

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

Live at **https://library-api-72865.onrender.com** (Render free web service, Frankfurt: Docker, root directory `examples/backend`, health check `/health`).
The database is a separate `library` schema in a Supabase project (session pooler, eu-west-1) – environment variables:
`DATASOURCES_DEFAULT_URL=jdbc:postgresql://aws-1-eu-west-1.pooler.supabase.com:5432/postgres?sslmode=require&currentSchema=library`,
`DATASOURCES_DEFAULT_USERNAME=postgres.<project-ref>`, `DATASOURCES_DEFAULT_PASSWORD`, `DB_SCHEMA=library`.
Flyway creates the schema, tables and demo data on the first start.

## Screenshots (actual execution)

Taken by [`demo-screenshots.yml`](.github/workflows/demo-screenshots.yml): PostgreSQL 17, the backend jar and the Angular app run in GitHub Actions and Playwright uses the application.
Full request/response text: [`doc/screenshots/api-transcript.md`](doc/screenshots/api-transcript.md).

| | |
|---|---|
| User interface | [home](doc/screenshots/ui-00-home.png) · [books](doc/screenshots/ui-01-book-list.png) · [filters](doc/screenshots/ui-02-filters.png) · [form validation](doc/screenshots/ui-03-form-validation.png) · [409 duplicate ISBN](doc/screenshots/ui-04-server-409-duplicate-isbn.png) · [create](doc/screenshots/ui-05-create-book.png) · [borrow](doc/screenshots/ui-06-borrow-success.png) · [409 no copies](doc/screenshots/ui-07-borrow-409-no-copies.png) · [409 author has books](doc/screenshots/ui-08-authors-delete-409.png) · [author's books](doc/screenshots/ui-09-author-books.png) · [loans](doc/screenshots/ui-10-loans.png) · [statistics](doc/screenshots/ui-11-stats.png) |
| REST API | [info/health](doc/screenshots/api-01-info-health.png) · [filters](doc/screenshots/api-02-books-filter.png) · [201](doc/screenshots/api-03-create-201.png) · [PUT/DELETE/404](doc/screenshots/api-04-update-delete.png) · [400](doc/screenshots/api-05-validation-400.png) · [409](doc/screenshots/api-06-conflict-409.png) · [loans](doc/screenshots/api-07-loans-transaction.png) · [aggregates](doc/screenshots/api-08-stats-authors.png) · [author's books](doc/screenshots/api-09-author-books.png) |
| Running and tests | [backend startup](doc/screenshots/run-01-backend-startup.png) · [backend tests](doc/screenshots/run-02-backend-tests.png) · [frontend tests](doc/screenshots/run-03-frontend-tests.png) · [SQL 1](doc/screenshots/sql-01-joins-groupby.png) · [SQL 2](doc/screenshots/sql-02-transaction-flyway-explain.png) |

![Book list](doc/screenshots/ui-01-book-list.png)

## Deployment (frontend)

[`frontend-pages.yml`](.github/workflows/frontend-pages.yml) tests and builds the Angular app with `--base-href /presentation-micronaut-angular/`,
copies `index.html` to `404.html` (deep links), and deploys to GitHub Pages on every push to `main`
(enable once: *Settings → Pages → Source: GitHub Actions*). The production `environment.ts` points at the Render backend.

![Deployment](doc/deployment.png)

## Limitations

No authentication (demo data only) · no pagination · ISBN format check without checksum · free hosting with cold starts and connection limits ·
end-to-end browser run on demand, not on every push · **no performance measurements – we make no speed claims** · Micronaut 4.10 (5.x exists; 4.10 chosen for maturity).

## References

Micronaut https://docs.micronaut.io · Micronaut Data https://micronaut-projects.github.io/micronaut-data/latest/guide/ ·
PostgreSQL 17 https://www.postgresql.org/docs/17/ · Flyway https://documentation.red-gate.com/flyway ·
Testcontainers https://java.testcontainers.org · Angular https://angular.dev · RxJS https://rxjs.dev · Vitest https://vitest.dev · Playwright https://playwright.dev · Render https://render.com/docs · Supabase https://supabase.com/docs · GitHub Pages https://docs.github.com/pages
