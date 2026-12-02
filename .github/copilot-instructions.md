# Repository instructions

- This is a Java 17 Spring Boot reconciliation workshop. Use the Maven Wrapper
  and keep application code in `com.example.reconciliation`.
- Follow the existing design: `WorkshopAuthenticationFilter` establishes the
  merchant for `/api/`; `DemoBatches` holds validated in-memory fixtures;
  `ReconciliationRuns` computes and stores merchant-owned runs; `ApiController`
  and `ApiExceptionHandler` implement the HTTP API.
- Keep the workshop self-contained: no database, Docker, external runtime APIs,
  or frontend. In-memory state resets on restart.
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
