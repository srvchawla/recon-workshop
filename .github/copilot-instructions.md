# Repository instructions

- This is a Java 17 Spring Boot reconciliation workshop. Use the Maven Wrapper
  and keep application code in `com.example.reconciliation`.
- Follow the existing design: `WorkshopAuthenticationFilter` establishes the
  merchant for `/api/`; `DemoBatches` holds validated in-memory fixtures;
  `ReconciliationRuns` computes and stores merchant-owned runs; `ApiController`
  and `ApiExceptionHandler` implement the HTTP API.
- Keep the workshop self-contained: no database, Docker, or external runtime
  APIs. In-memory state resets on restart.
- A React + TypeScript frontend may live in `frontend/` and must call only this
  backend's `/api/` contract. Keep bearer tokens in memory only (never in
  storage, URLs, or logs), surface API errors explicitly, and keep the UI
  keyboard-accessible.
- The fixed bearer tokens are for the workshop only, not production
  authentication. Never log tokens or authorization headers, and preserve
  merchant isolation.
- Do not return fabricated successes for unfinished behavior. Surface errors
  explicitly.
- Read [API.md](../API.md) for API changes and keep the contract, implementation,
  and tests consistent.
- Run `./mvnw test` with Java 17 for behavior changes. Start the demo with
  `./mvnw spring-boot:run`; see [README.md](../README.md) for Java and Maven
  setup.
- The Maven Wrapper may need network access to download Maven and dependencies.
- Frontend setup and all four exercises are in the root README. Keep one README.
- Exercise prompts live in `.github/prompts/`. Do not commit, push, switch branches,
  or edit the backend while executing them.
- Testing dependencies and configurations are prepared in `frontend/`; reuse them.
  Run `npm run check` there with the frontend on port 5175 and API on port 18080.
- Respect permission denials; do not retry through alternate commands, tools,
  registries, or scripts. Run independent permitted checks, report blockers once,
  and finish. Never report skipped checks as passed.
