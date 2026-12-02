# Recon Studio: frontend workshop solution

This is the answer-key frontend for the reconciliation backend in this repository.
No database, external API, or external fonts are needed.
Tokens are public workshop fixtures, not production authentication.

## Run

From the repository root, select Java 17 and start the API:

```sh
JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
  MAVEN_SKIP_RC=true ./mvnw spring-boot:run \
  '-Dspring-boot.run.arguments=--server.port=18080 --server.address=127.0.0.1'
```

In a second terminal, from the repository root:

```sh
cd frontend
npm install
npm run dev
```

Open http://127.0.0.1:5174. Select **Use merchant A**, then **Enter workspace**,
choose `batch-a`, and run it. `batch-duplicates` demonstrates the 422 error.
Try merchant B to see a separate set of batches. A run URL copied from one merchant
returns 404 when opened under the other merchant. Runs reset when the API restarts.

The dev server proxies `/api` to `127.0.0.1:18080`. Tokens remain in React memory;
signing out or reloading clears them. There is no production deployment configured.
Browser diagnostics for failed API calls contain only the operation name and status,
never tokens, headers, run IDs, or payment records.

## Verify

With both servers running, from `frontend/` install Playwright's Chromium if needed, then run:

```sh
npx playwright install chromium
npm run check
```

Checks include lint, TypeScript, unit tests, real-API browser flows, axe scans, and
a production build. Browser tests create runs in the in-memory backend.

## Four exercise checkpoints

1. **Context and design:** inspect the root `.github/instructions/` and design skill.
2. **Interactive flow:** sign in, select a batch, run it, filter results, and expand a row.
3. **Break it:** use an invalid token, `batch-duplicates`, or another merchant's run URL.
4. **Prove it:** run `npm run check`, keyboard navigation, and accessibility checks.

Reusable prompts are in the root `.github/prompts/`; validate generated changes before accepting them.
