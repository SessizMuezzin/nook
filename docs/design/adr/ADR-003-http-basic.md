# ADR-003 – HTTP Basic, stateless, two roles

**Status:** accepted · **Date:** NOOK-5 · **Related:** SR-15, NFR-03

**Decision.** Spring Security with HTTP Basic on every `/api` request, no session (stateless), roles
`STUDENT` and `STAFF` from the `app_user` table, passwords stored as bcrypt. The 401 response has no
`WWW-Authenticate` header so browsers do not show their own login dialog; the page sends the header itself.
CSRF protection is off because no cookie authenticates a request.

**Consequences.** + Simple to test (MockMvc `httpBasic`, REST Assured `preemptive().basic`).
− Password on every request: production would need HTTPS (out of scope; university SSO is out of scope).
− bcrypt on every request dominates response time (~100 ms of the 138 ms p95 in NFR-01) – acceptable for
the threshold; a token/session would be the next step if it were not.
