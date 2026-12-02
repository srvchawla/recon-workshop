---
applyTo: 'API.md, src/main/java/com/example/reconciliation/**/*.java, src/test/java/com/example/reconciliation/**/*.java'
---

# API contract

- Read [API.md](../../API.md) before changing API behavior. Keep the contract,
  implementation, and relevant tests in sync for intentional changes.
- Preserve the documented methods, HTTP statuses, headers, request validation,
  JSON field names, and `{"error":"..."}` error shape.
- All `/api/` requests require a valid workshop bearer token. Derive the merchant
  server-side; authentication failures return `401`, `WWW-Authenticate: Bearer`,
  and `{"error":"Unauthorized"}`.
- Scope batches and runs to the authenticated merchant. For each resource type,
  return the same `404` response for unknown and inaccessible resources; never
  expose another merchant's identifiers or records.
- A successful reconciliation POST creates a distinct run synchronously, even
  when it finds discrepancies, and returns `201` with a `Location` header.
  Duplicate references in either source return `422` without creating a run.
- Preserve case-sensitive reference matching, currency comparison before amount,
  merchant input order followed by unmatched provider input order, `null` for
  missing records, and signed integer amounts in the currency's smallest unit.
- Use `ApiControllerTest` for HTTP behavior and `ReconciliationRunsTest` for
  matching behavior. Cover validation, errors, and merchant isolation as
  relevant; run `./mvnw -Dtest=ApiControllerTest,ReconciliationRunsTest test`
  or the full `./mvnw test` suite.
