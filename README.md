# Build a reconciliation frontend

**Four exercises. One branch.**
[Preview the solution](https://srvchawla.github.io/recon-workshop/) (screenshot).

## Prerequisites

- VS Code with GitHub Copilot Agent mode, Git, Java 17, and Node.js/npm.
  Node **26.13.1** was used to verify this starter.
- Internet access for Maven, npm, and Playwright's browser download.
- Basic HTML/CSS and JavaScript/TypeScript familiarity. No database or Docker.

## Start here

Fork this repository first if you want your own remote for pushing.
When forking, uncheck **Copy the main branch only** to include the starter branch.
Replace the clone URL with your fork's URL if you forked:

```sh
git clone --branch workshop/frontend-start --single-branch https://github.com/srvchawla/recon-workshop.git
cd recon-workshop
```

Open this folder in VS Code. Stay on this branch for all four exercises.
The scaffold, design skill, instructions, and test tools are already configured.
**Do not run `npm create vite` or copy the solution code.**

### Terminal 1: backend

```sh
java -version
./mvnw -version
./mvnw test
./mvnw spring-boot:run '-Dspring-boot.run.arguments=--server.port=18080 --server.address=127.0.0.1'
```

Java and Maven must both report **Java 17**. Select your Java 17 installation with
`JAVA_HOME` and add `$JAVA_HOME/bin` to `PATH` if needed. If local Maven startup
configuration overrides it, prefix Maven commands with `MAVEN_SKIP_RC=true`.
On Windows use `mvnw.cmd`. Reuse your own existing workshop server if already
running on 18080; do not stop an unrelated process.

### Terminal 2: frontend

```sh
cd frontend
npm ci
npx playwright install chromium
npm run dev
```

Open **http://127.0.0.1:5175**. Leave both terminals running. Install dependencies
and Chromium before the exercises, not during the test prompt. No separate
frontend README is needed.

## Exercises

In Copilot Chat, choose **Agent** (Fusion Standard is sufficient to start), type
`/`, and select each prompt in order. If a prompt is not listed, use Chat's
**Configure Chat > Prompt Files** menu to open/run it. The files are in the root
[.github/prompts/](.github/prompts/).

| Done | Prompt | Check before continuing |
| --- | --- | --- |
| [ ] | [/exercise-1-design](.github/prompts/exercise-1-design.prompt.md) | Sign-in form and responsive shell; no invented results |
| [ ] | [/exercise-2-build](.github/prompts/exercise-2-build.prompt.md) | A runs `batch-a`: **5 total, 1 matched, 4 need attention**; expand PAY-102: **$75 vs $70**; filter to four discrepancies |
| [ ] | [/exercise-3-harden](.github/prompts/exercise-3-harden.prompt.md) | Wrong token: 401; duplicates: 422/no run; A's link as B: 404/no A data; keyboard and mobile work |
| [ ] | [/exercise-4-verify](.github/prompts/exercise-4-verify.prompt.md) | Focused tests added and permitted checks pass |

Save A's run URL before signing out to try it as B. Reloading clears the token.
For a network-failure check, go offline in DevTools after a successful run and
submit again: expect an uncertain-outcome warning, no old results, no retries.
Return online afterwards.

## Checks and permissions

From `frontend/`, with both servers running:

```sh
npm run check
```

This runs lint, types, unit tests, browser tests, and build. The starter has
**no unit tests yet**: `test:unit` explicitly allows that until Exercise 4.
Its browser smoke test checks only the initial screen's accessibility/mobile
layout; a green starter check does not verify the unfinished reconciliation UI.

Browser flows added in Exercise 4 create disposable runs in the **local** backend.
Approve only actions you intend to allow. A denied POST means those tests remain
unverified: do not retry via another tool or the full check script. Run independent
permitted checks, report blockers once, and stop. Never claim skipped checks pass.
For an install/network failure, resolve access with your workshop host rather
than changing registries to work around a denial.

## Finish

- Review your changes; the prompts do not commit, push, or switch branches.
- Optionally commit/push to your fork and merge into **your fork's `main`**.
  Keep the backend alongside the frontend. A single-branch clone may need to
  fetch `main` first; a pull request in your fork is the simplest option.
- Use the [solution branch](https://github.com/srvchawla/recon-workshop/tree/workshop/frontend-solution)
  as your answer key. No per-exercise branches are needed.

## API and demo limits

See [API.md](API.md) for the complete contract. The public demo tokens are
`workshop-token-a` and `workshop-token-b`, not production credentials.
All `/api/` requests require a token; an unauthenticated 401 is expected.
Keep tokens in memory only, never storage, URLs, or logs.

The API is on **18080**; the exercise frontend is on **5175** and proxies `/api`
to it. The separate local solution uses **5174**. GitHub Pages is a screenshot,
not a hosted Java API or interactive app.

The backend is synchronous, limited to seeded batches, and stores runs in memory.
Restarting clears runs; old links return 404. There is no upload, persistence,
expiration, database, external payment integration, or production authentication.
Repeated requests grow memory usage until restart.
