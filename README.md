# ShopBear

ShopBear is a food delivery platform organized as a monorepo. Each backend domain is intended to become an independently buildable and deployable service. The current implementation lives in `services/user-service`; the other service folders are architecture placeholders.

## Repository layout

- `services/user-service`: identity, authentication, and customer account profile APIs (Spring Boot / Java 21)
- `services/catalog-service`: planned restaurant and menu catalog
- `services/fulfillment-service`: planned order fulfillment and delivery operations
- `services/commerce-service`: planned cart, pricing, checkout, and payment orchestration
- `frontend`: React 19 / Vite 8 application scaffold; feature UI and API integration are still to be implemented
- `infrastructure`: local system orchestration and shared infrastructure configuration

Each service owns its code and data. Do not make one service read or write another service's database directly. Clients should use a stable public API entry point; an API gateway/reverse proxy can be added when there are multiple running services.

## Run the current service

Requirements: Java 21, Docker with Compose.

1. Start the user service and its dedicated PostgreSQL database:

   ```sh
   docker compose -f infrastructure/docker-compose.yml up --build
   ```

2. The user service listens at `http://localhost:8081`; PostgreSQL is available on port `5433` to avoid colliding with a local database.
3. Build locally with the repository Maven wrapper:

   ```sh
   ./mvnw -f services/user-service/pom.xml clean package
   ```

   On Windows use `mvnw.cmd`.

Copy `infrastructure/.env.example` to `.env` at the repository root and set `SHOPBEAR_JWT_SECRET` to a randomly generated secret (for example, `openssl rand -base64 48`). Compose requires this value and will not start without it. Database defaults are for local development only; change them for any shared or deployed environment. Database schema auto-update is enabled for local development; use versioned migrations before deploying services to persistent environments.

## Current API

Authentication endpoints remain under `/auth` for compatibility:

- `POST /auth/register`
- `POST /auth/login`
- `POST /auth/refresh`

## Run the frontend

Requirements: Node.js and npm.

```powershell
cd frontend
npm install
npm run dev
```

Vite serves the app at `http://localhost:5173` by default. The current page is a minimal ShopBear home page; the frontend package also provides `npm run build`, `npm run lint`, and `npm run preview`. API auth is available at `http://localhost:8081`; there is no Vite proxy yet.

The repository has no API gateway. The frontend defaults to the user service URL and supports a `VITE_API_BASE_URL` override, but it does not call backend endpoints yet. See [`document/architecture-and-usage.md`](document/architecture-and-usage.md) for the frontend source layout and feature structure.

