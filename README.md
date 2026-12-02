# Reconciliation workshop: frontend solution

The answer key for a React + TypeScript frontend backed by the Java 17 Spring Boot
reconciliation API. Start here for setup, the workshop walkthrough, and checks.

## Show the solution first

**[Open the hosted solution showcase](https://srvchawla.github.io/recon-workshop/)**

GitHub Pages shows a **static screenshot**, not an interactive app. It cannot run
the Java API. The screenshot uses only seeded workshop data; run both servers below
to try the real forms, filters, errors, and merchant isolation.

![Recon Studio showing five records, one match, four discrepancies, and the expanded payment amount comparison.](docs/assets/recon-dashboard.png)

## Run the full app locally

You need **Java 17** and **Node.js 22.12+ with npm**. The first run downloads Maven
and npm dependencies. Open two terminals in the repository root.

### 1. Start the backend

```sh
java -version
./mvnw -version
./mvnw spring-boot:run '-Dspring-boot.run.arguments=--server.port=18080 --server.address=127.0.0.1'
```

Both version commands must show Java 17. If they do not, select Java 17 with
`JAVA_HOME` and add `$JAVA_HOME/bin` to `PATH`. If a local Maven startup configuration
overrides that setting, prefix Maven commands with `MAVEN_SKIP_RC=true`.
If port 18080 is occupied by this workshop's backend, reuse it; do not stop an
unrelated process.

### 2. Start the frontend

In the second terminal:

```sh
cd frontend
npm ci
npm run dev
```

Open **http://127.0.0.1:5174**. The frontend proxies `/api` to the backend on port
18080. Stop each server with Ctrl+C in its terminal when finished.

### 3. Try the solution

| Try this | Expected result |
| --- | --- |
| **Use merchant A** > **Enter workspace**, then run `batch-a` | 5 records, 1 matched, 4 need attention |
| Expand `PAY-102` | Merchant amount $75.00 vs provider amount $70.00 |
| Select **Needs attention** | Only the 4 discrepancies remain |
| Run `batch-duplicates` | A 422 error; no run is created |
| Open merchant A's run URL, sign out, then sign in as B | Run not found (404); no merchant A records |
| Sign in with an invalid token | An explicit authentication error (401) |
| Reload the page | Token is cleared; sign in again |

Tokens stay in React memory, never browser storage, URLs, or logs. Diagnostics
contain only the operation name and status. An interrupted create request warns
that a run may have been created and is not automatically retried.

## Four exercises, one branch

Show the hosted showcase first, then work on a **backend-only exercise branch**,
not this solution branch. The facilitator uses `facilitator/frontend`; each
developer uses one personal branch for all four exercises. No per-exercise branches
or checkpoint switching are needed. Exercise branches must allow a frontend in
their Copilot instructions.

1. **Context and design:** provide the API contract, design direction, and acceptance
   criteria. See the [frontend instructions](.github/instructions/frontend.instructions.md)
   and [design skill](.github/skills/recon-design-system/SKILL.md) for the answer key.
2. **Interactive flow:** build sign-in, batch selection, reconciliation, filters,
   and expandable results.
3. **Break it safely:** refine validation, loading and error states, keyboard access,
   and merchant isolation. Never replace a failed API call with fake success.
4. **Prove it works:** add focused tests, run the checks below, and review the rendered
   app at desktop and mobile sizes.

The answer key includes [reusable prompts](.github/prompts/). Keep the backend;
add the frontend alongside it. At the end, optionally open a pull request to merge
the completed branch into `main`. In a shared repository, coordinate which solution
is merged rather than overwriting one another.

## Check your work

From the repository root, with Java 17 selected:

```sh
./mvnw test
```

With both local servers running, from `frontend/`:

```sh
npx playwright install chromium
npm run check
```

The frontend check runs lint, TypeScript, unit tests, real-API browser flows,
accessibility scans, and a production build. Browser tests create runs in memory.
Also try keyboard-only navigation and a narrow mobile viewport.

## API quick reference

The public, workshop-only tokens are `workshop-token-a` (merchant A) and
`workshop-token-b` (merchant B). They are **not production authentication**.

```sh
curl -sS -H 'Authorization: Bearer workshop-token-a' http://127.0.0.1:18080/api/batches
curl -sS -H 'Authorization: Bearer workshop-token-b' http://127.0.0.1:18080/api/batches

curl -i -X POST http://127.0.0.1:18080/api/reconciliation-runs \
  -H 'Authorization: Bearer workshop-token-a' -H 'Content-Type: application/json' \
  -d '{"batchId":"batch-a"}'
```

Merchant A has `batch-a` and `batch-duplicates`; B has `batch-b`. Successful creation
returns `201 Created` with a generated run ID and a `Location` header. Fetch that run
with the same merchant's token:

```sh
curl -i -H 'Authorization: Bearer workshop-token-a' 'http://127.0.0.1:18080/api/reconciliation-runs/<run-id>'
```

See [API.md](API.md) for complete request and response shapes.

## Demo limits

- Restarting the backend resets the seeded batches and deletes all runs.
- Runs have no expiration or deletion endpoint; repeated requests grow memory usage
  until restart. Each backend instance has independent state.
- Processing is synchronous and limited to seeded batches. There is no upload,
  database, external payment integration, or production authentication.
- Pages hosts only the visual showcase. There is no hosted backend or production
  deployment of the interactive app.

## Update the hosted showcase

The [Pages workflow](.github/workflows/pages.yml) publishes only [docs/](docs/) on
pushes to `workshop/frontend-solution`. It does not publish the repository source
or run the backend. Both the repository and the showcase are public.

After changing the UI, recapture the local app running `batch-a` with `PAY-102`
expanded and replace [the screenshot](docs/assets/recon-dashboard.png). Use only
seeded workshop data and never capture tokens. Push the screenshot to the solution
branch to update the showcase and the image above.
