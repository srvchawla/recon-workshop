---
applyTo: "frontend/src/**/*.{ts,tsx,css}"
---

# Frontend workshop guardrails

- Follow the repository's [API contract](../../API.md). Never invent successful API responses.
- Use strict TypeScript and the shared typed API client.
- Keep workshop bearer tokens in memory only. Do not log them, put them in URLs or browser storage, or use HTML injection.
- Show loading, empty, error, and success states. Treat uncertain network failures of POST as potentially completed.
- Use semantic HTML, keyboard-operable controls, visible focus, meaningful labels, and status text in addition to color.
- Test behavior, not implementation details. Run `npm run check` from `frontend/` with both local servers running.
- Keep setup and verification instructions in the [root README](../../README.md), not a separate frontend README.
