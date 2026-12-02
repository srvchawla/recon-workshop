---
description: "Exercise 3: refine errors, merchant isolation, accessibility, and safe diagnostics."
agent: agent
---

Harden the existing frontend; skip behavior already implemented:

- Empty token: inline error and focus. On 401 clear auth and merchant data and
  explain. Show 404 and 422 errors; duplicates must say no run was created.
- Before POST clear old results and `?run=`. A network failure must warn that a
  run may have been created; never retry automatically or show stale success.
- Preserve a run link on sign-out but hide its data. Signing in as another
  merchant must show the backend's 404, never the first merchant's records.
- Keep tokens memory-only. Log at most operation/status, never tokens, headers,
  run IDs, or payment records.
- Check labels, keyboard use, focus, live status, contrast, reduced motion, and
  a 375px layout without horizontal page overflow.

Inspect the running app at `http://127.0.0.1:5175` with browser tools if available
and permitted; otherwise give manual checks. Respect denied actions; do not
repeat them using another tool or script. Report blocked checks once, then stop.
No installs, broad refactors, backend changes, server restarts, or Git actions.
