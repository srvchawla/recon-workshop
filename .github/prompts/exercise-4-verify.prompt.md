---
description: "Exercise 4: add focused tests with the installed tools and report verified results."
agent: agent
---

Reuse the installed Vitest/Testing Library, Playwright, axe, and existing
configuration. Do not install dependencies, change registries, or download
browsers. Keep the existing smoke check; no broad audit or new tooling.

Add three focused tests, reusing existing tests where possible:
1. A component validation/error test with mocked API requests.
2. A real-backend happy path: batch-a gives 5/1/4; PAY-102 expands to $75/$70;
   filtering shows four discrepancies.
3. A real-backend merchant-isolation test: create A's run, sign out, sign in
   as B, expect 404 and no A records. Assert tokens aren't in browser storage.

The smoke check already covers an axe scan and 375px overflow. Use the existing
frontend on 5175 and backend on 18080. Never restart shared servers.
Remove `--passWithNoTests` from test:unit now that real unit tests exist.

If allowed, run `npm run check` from `frontend/` and fix failures introduced by
these edits. If a POST or other action is denied, do not retry it through
check/test:e2e, another command, or another tool. Run only independent permitted
checks (lint, typecheck, unit tests, build). If a dependency/browser is missing,
record that blocker, not an installation attempt.

Finish once with passed/failed/skipped results and outstanding manual checks.
Do not claim skipped checks passed or repeat blocked status messages.
No backend changes, unrelated refactoring, Git actions, or extra documentation.
