# API contract

All `/api/` requests require a workshop token: `Authorization: Bearer workshop-token-a` or `Bearer workshop-token-b`. Tokens map server-side to merchant A or B. Missing, malformed, or invalid tokens return `401`, `WWW-Authenticate: Bearer`, and `{"error":"Unauthorized"}`.

## GET /api/batches

Implemented. Lists only the authenticated merchant's seeded batches.

Example for merchant A, `200 OK`:

```json
[{"id":"batch-a","merchantRecordCount":4,"providerRecordCount":4},{"id":"batch-duplicates","merchantRecordCount":2,"providerRecordCount":2}]
```

Merchant B receives `[{"id":"batch-b","merchantRecordCount":1,"providerRecordCount":1}]`.

## POST /api/reconciliation-runs

Accepts JSON `{"batchId":"batch-a"}`, runs reconciliation synchronously, and returns `201 Created` with a `Location` header pointing to the new run and a completed run object, even when discrepancies are found. Each successful request creates a new run. Malformed JSON or missing, blank, or non-string `batchId` returns `400`; an unknown or another merchant's batch returns `404`. A duplicate reference within either source returns `422` and creates no run. Merchant A's separate `batch-duplicates` fixture demonstrates this error without changing `batch-a`.

Errors use a JSON object with an `error` string. For example, an inaccessible or unknown batch returns `{"error":"Batch not found"}`; duplicate references return `{"error":"Duplicate payment references in batch"}`. Errors do not include another merchant's records or identifiers.

Send `Content-Type: application/json`. An empty body or malformed JSON returns
`400` with `{"error":"Invalid JSON request"}`. A missing, null, blank, or
non-string `batchId` returns `400` with
`{"error":"batchId must be a non-blank string"}`. An unsupported request media
type returns `415` with `{"error":"Unsupported Media Type"}`.

## GET /api/reconciliation-runs/{id}

Returns the completed run to its owning merchant, or `404` for an unknown or another merchant's run. A run object has the following shape (ID and abbreviated results are illustrative):

```json
{
  "id":"run-123",
  "batchId":"batch-a",
  "summary":{"total":5,"matched":1,"amountMismatch":1,"currencyMismatch":1,"missingProvider":1,"missingMerchant":1},
  "results":[{
    "paymentReference":"PAY-101",
    "status":"MATCHED",
    "merchantRecord":{"paymentReference":"PAY-101","currency":"USD","amountMinor":10000},
    "providerRecord":{"paymentReference":"PAY-101","currency":"USD","amountMinor":10000}
  }]
}
```

Statuses are `MATCHED`, `AMOUNT_MISMATCH`, `CURRENCY_MISMATCH`, `MISSING_PROVIDER`, and `MISSING_MERCHANT`. The absent record is `null`. References match exactly and case-sensitively; currency is compared before amount. Results preserve merchant input order followed by unmatched provider input order. Amounts are signed integers in the currency's smallest unit. Runs exist only in memory and disappear on restart.

Unknown and inaccessible runs both return `{"error":"Run not found"}`. There
is no expiration, deletion, or persistence of runs; each instance stores its own
runs. A successful POST is not idempotent: repeating it creates a distinct run
with a new ID, even for the same batch.
