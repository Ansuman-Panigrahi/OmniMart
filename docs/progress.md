# OmniMart — Progress & Next Steps

> Concise handoff file so any session/machine can pick up immediately without re-reading the whole repo.

## Key Decisions Locked In
- **Approach:** Learn while doing (10–15 min concept-first micro-loop, user writes code manually).
- **Login UI:** Single Angular SPA (`frontend/`) serves the login page; `auth-service` is a stateless REST API.
- **Tokens:**
  - Frontend ↔ Backend: Short-lived `Authorization: Bearer <JWT>` access token (in-memory) + long-lived `HttpOnly`, `SameSite=Lax` refresh token cookie.
  - Backend ↔ Backend: `Authorization: Bearer <JWT>` via `RestClient`.
- **Database:** MySQL 8.4 (`omnimart_auth`) + Flyway forward-only migrations + `ddl-auto=validate`.
- **Roles:** 1 role per user account (`users.role_id` → `roles.id`); seller accounts are separate from customer accounts.

---

## Current Progress (`auth-service`)
- [x] `V1__init_auth_schema.sql` — `roles`, `users` tables + seeded roles (`USER`, `ADMIN`, `SELLER`).
- [x] `AuthProvider` (`LOCAL`, `GOOGLE`) & `UserRoles` enums.
- [x] `Role` & `User` JPA entities (`@ManyToOne` role, `@CreationTimestamp`/`@UpdateTimestamp`).
- [x] `RoleRepository` & `UserRepository`.
- [x] `CustomUserDetailsService` (implements `UserDetailsService`, compiles cleanly).

---

## Next Up (In Order)
1. **Finish Slice 1 (`SecurityConfig`):**
   - Create `SecurityConfig.java` (`SecurityFilterChain` stateless + CSRF disabled + CORS for `localhost:4200`, `BCryptPasswordEncoder`, `AuthenticationManager`).
   - Run `auth-service` against MySQL to verify Flyway + `ddl-auto=validate`.
2. **Slice 2 (JWT + Auth Endpoints):**
   - Learn: JWT structure/signing, `OncePerRequestFilter`, `SecurityContextHolder`, refresh/logout trade-offs.
   - Implement: `JwtService`, `JwtAuthenticationFilter`, `/api/v1/auth/register`, `/login`, `/refresh`, `/logout`, `@PreAuthorize` test.
3. **Slice 3 (Google OAuth2 / OIDC):**
   - Learn: Authorization Code Flow, PKCE, OIDC ID token vs access token, JWKS.
   - Implement: Google Cloud Console client, `spring-boot-starter-oauth2-client`, `OAuth2AuthenticationSuccessHandler` (find/create local user, assign local role, issue OmniMart JWT).
4. **Slice 4 (Angular Login UI):**
   - Login/register page + "Continue with Google" button + HTTP interceptor.
