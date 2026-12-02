# Agent instructions

## Architecture

- Java 17, Spring Boot, Maven Wrapper; application package `com.example.reconciliation`.
- `WorkshopAuthenticationFilter` maps fixed demo bearer tokens to server-side merchant identities for `/api/` requests.
- `DemoBatches` holds immutable, startup-validated merchant and provider records in memory; `ApiController` exposes merchant-scoped summaries.
- `ReconciliationRuns` reconciles batches and stores merchant-owned runs in memory. The API contract is in `API.md`.

## Commands

- Run tests: `./mvnw test`
- Start: `./mvnw spring-boot:run`

Use Java 17. Maven Wrapper may need network access to download Maven and dependencies.

## Scope boundaries

- No database, Docker, external runtime APIs, or frontend.
- Demo tokens are workshop-only; do not treat them as production authentication or log them.
- Do not return fake successes for unfinished endpoints. Preserve merchant isolation.
- In-memory state resets on application restart.
