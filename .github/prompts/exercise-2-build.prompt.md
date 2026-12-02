---
description: "Exercise 2: connect sign-in, batches, reconciliation, and results to the real API."
agent: agent
---

Use the frontend instructions and design skill. Read [API.md](../../API.md).
Connect the existing shell to real `/api/` requests using a typed client:

- Sign in with an in-memory token. Demo buttons use the public workshop fixtures
  `workshop-token-a` and `workshop-token-b`. Load only the merchant's batches.
- Select a batch and POST one reconciliation request per submission. Disable
  duplicate submissions while loading. Never retry a POST automatically.
- Show real total/matched/needs-attention cards, status filters, and a semantic
  results table with expandable merchant/provider details and formatted money.
  Handle missing records explicitly, not as zero.
- Set `?run=<id>` after success; authenticate before fetching a shared run link.
  Clear token and merchant data on sign-out, preserving the run link.
- Show loading, empty, API-error, and network-error states. No fabricated results.
  Never put tokens in storage, URLs, or logs.

Preserve the design and backend. Reuse installed dependencies, including
lucide-react; do not install packages. Run `npm run build` from `frontend/` once
and fix errors caused by your edits. No browser tests or Git actions.
Report the actual build result, or a blocker once if the command is denied.
