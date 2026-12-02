# Reconciliation workshop

This Java 17 Spring Boot demo reconciles seeded merchant and provider payment records.
The Maven Wrapper downloads Maven and dependencies on first use.

## Run

Ensure Java 17 is selected for both Java and Maven, then run the tests and start the server:

```sh
java -version
./mvnw -version
./mvnw test
./mvnw spring-boot:run
```

The server listens on `http://localhost:8080`. If Maven selects a different JDK, set
`JAVA_HOME` to your Java 17 installation and add `$JAVA_HOME/bin` to `PATH`. If a
local Maven startup configuration overrides `JAVA_HOME`, use
`MAVEN_SKIP_RC=true ./mvnw -version` and prefix the test and startup commands
with `MAVEN_SKIP_RC=true` as well.

## Demo requests

The public, workshop-only bearer tokens map to separate merchants:
`workshop-token-a` for merchant A and `workshop-token-b` for merchant B.
They are not production authentication.

In another terminal, list each merchant's batches:

```sh
curl -sS -H 'Authorization: Bearer workshop-token-a' http://localhost:8080/api/batches
curl -sS -H 'Authorization: Bearer workshop-token-b' http://localhost:8080/api/batches
```

Both return `200 OK`. Merchant A receives:

```json
[{"id":"batch-a","merchantRecordCount":4,"providerRecordCount":4},{"id":"batch-duplicates","merchantRecordCount":2,"providerRecordCount":2}]
```

Merchant B receives:

```json
[{"id":"batch-b","merchantRecordCount":1,"providerRecordCount":1}]
```

Create a run for merchant A:

```sh
curl -i -X POST http://localhost:8080/api/reconciliation-runs \
  -H 'Authorization: Bearer workshop-token-a' -H 'Content-Type: application/json' \
  -d '{"batchId":"batch-a"}'
```

Expect `201 Created`, a `Location` header, and a run with a generated `id` and
summary `{"total":5,"matched":1,"amountMismatch":1,"currencyMismatch":1,"missingProvider":1,"missingMerchant":1}`.
The five results are `MATCHED`, `AMOUNT_MISMATCH`, `MISSING_PROVIDER`,
`CURRENCY_MISMATCH`, and `MISSING_MERCHANT`, in that order.

Replace `<run-id>` with the returned `id`:

```sh
curl -i -H 'Authorization: Bearer workshop-token-a' 'http://localhost:8080/api/reconciliation-runs/<run-id>'
```

Expect `200 OK` and the same run object. Using merchant B's token for this run
returns `404`; missing or invalid tokens return `401`. See the [API contract](API.md)
for request validation, error responses, and the complete result shape.

## Demo limitations

All records and runs are held in memory: restarting the application resets the
seeded batches and deletes every run. There is no database or external payment
provider integration.
