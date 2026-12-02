---
applyTo: "frontend/**"
---

# Frontend workshop

- Follow [API.md](../../API.md); preserve the backend and merchant isolation.
- Use strict TypeScript and real `/api/` requests. Never fabricate success.
- Keep bearer tokens in memory only, never storage, URLs, or logs.
- Surface loading, empty, error, and uncertain POST outcomes explicitly.
- Never automatically retry a reconciliation POST.
- Use labels, semantic HTML, keyboard access, visible focus, and status text.
- Reuse installed tools. Keep setup in the root README, not a frontend README.
- Respect permission denials. Never reroute a denied action through another tool.
- Run independent permitted checks; report blocked checks once, then stop.
- Never claim skipped checks passed. Do not commit or push during exercises.
