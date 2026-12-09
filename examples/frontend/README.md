# Library frontend (Angular)

Angular 22 single-page application for the Micronaut library REST API in [`../backend`](../backend).
Created with `ng new library-frontend --directory examples/frontend --routing --style=css --ssr=false`.

## Running locally

```bash
# 1. backend (JDK 21 + Docker)
cd examples/backend && ./mvnw mn:run       # http://localhost:8080

# 2. frontend (Node.js 22+)
cd examples/frontend
npm install
npm start                                  # ng serve -> http://localhost:4200
```

The backend URL is set in `src/environments/environment.development.ts` (dev) and `src/environments/environment.ts` (production build).

## Structure

| Path | What it contains |
|---|---|
| `src/app/core/models.ts` | TypeScript interfaces for the JSON of the REST API |
| `src/app/core/library-api.ts` | `LibraryApi` service – one method per REST endpoint (`HttpClient`) |
| `src/app/core/api-errors.ts` | turns 400 / 404 / 409 responses into readable messages and field errors |
| `src/app/app.routes.ts` | URL → page component |
| `src/app/<page>/` | one standalone component per page (`.ts` + `.html` + `.css`) |

## Tests

```bash
npm test -- --watch=false    # ng test (Vitest)
```

## Deployment (GitHub Pages)

Workflow [`.github/workflows/frontend-pages.yml`](../../.github/workflows/frontend-pages.yml):
on every Pull Request it runs the tests and the production build; on a push to `main` it also deploys.

```bash
ng build --base-href /presentation-micronaut-angular/
cp dist/library-frontend/browser/index.html dist/library-frontend/browser/404.html   # SPA fallback
```

One-time setup in the repository: **Settings → Pages → Source: GitHub Actions**.
After the backend is deployed on Render, put its URL into `src/environments/environment.ts`.
