# MotherCare identity and access

Use this file for sign-in, sessions, roles, care assignments, and access to
protected records. Follow the root `AGENTS.md` approval rules before
changing authentication or permissions.

The implementation below was checked at commit `00f1960`.

## Current sign-in and session flow

1. Admin Web starts sign-in at `/auth/start/admin`. Mother PWA starts at
   `/auth/start/mother`. Spring Security delegates sign-in to Keycloak
   using OpenID Connect authorization code flow with PKCE.
2. At sign-in, `KeycloakSecurityConfig` reads `mothercare_roles` from
   the ID token. It accepts `Mother` and `Admin`, maps them to Spring
   authorities, and denies sign-in if neither role is present.
3. MotherCare links the Keycloak issuer and subject to a local user UUID.
   `GET /mother-care/api/v1/auth/me` returns that UUID, username, and
   application roles.
4. Both frontends use the Spring session cookie for API requests. Their
   API clients fetch CSRF information from `/autoauth/csrf` and send the
   returned header on requests that change state. Unauthenticated API
   requests receive `401`.
5. AutoAuth provides CSRF and CORS integration and Swagger support.
   `autoauth.jwt.enabled=false`. Spring Security restricts Swagger UI
   and the OpenAPI endpoints to `Admin`.

## Where to look

Backend Java paths below start at
`backend/MotherCare/src/main/java/org/FamilyLifeNetwork/MotherCare/`.

| Concern | Source |
| --- | --- |
| Sign-in, role mapping, session flow, and route access | `auth/KeycloakSecurityConfig.java` |
| Current user response | `auth/controllers/AuthController.java` |
| Keycloak identity to local user UUID | `user/UserRepository.java` |
| AutoAuth and Keycloak settings | `backend/MotherCare/src/main/resources/application.properties` |
| Frontend sign-in and API requests | `src/api/authClient.ts` in each app under `frontend/` |
| Frontend current user lookup | `src/api/currentUser.ts` in each app under `frontend/` |

## Portal access and record access

The current portal roles are `Mother` and `Admin`. For any protected
feature, trace the controller, service, and repository to verify who
can act on the specific record. A portal role alone does not establish
permission to read or change an individual family's records.

Keep proposed staff roles, counselor scope, private note visibility, and
export permissions labeled as open until their intended behavior is
confirmed and their enforcement is verified.

## Assignment scope and local provisioning at PR #77

At `e91e982`, `KeycloakSecurityConfig` adds Mother-only `/me/resource-assignments` and `/me/goals` paths and Admin-only assignment options and POST paths. These rules coexist with PR #76's catalog rules. The existing OIDC session, issuer/subject lookup, CORS, and CSRF helpers are reused.

Christian approved resource and premade-goal assignment by any authenticated Admin to any valid Parent profile. Pickers return IDs/names only. The server records the local user UUID performing each assignment. Parent read controllers also require the resolved local user to be a `Parent`, then query by that account's UUID. This permission applies to the assignment actions described in the [decision record](../../DECISIONS.md#milestone-1-staff-assignment-scope).

The committed first-login insert supplies only UUID, issuer, and subject. The local schema inspected during PR #77 testing requires `user_type` and parent-related fields, so PostgreSQL rejected login inserts. Local synthetic profiles and an unstaged WHERE NOT EXISTS guard allowed the demo to reuse existing accounts. That guard and the local accounts are excluded from the PR. Its browser results therefore do not establish fresh-account provisioning on the committed source. Resolve the insertion and Parent-profile setup before treating a fresh environment as supported. See [PR #77 findings](../../results/pr-77.md).

## Verify access changes

- Check anonymous, permitted, and role-denied cases with synthetic users.
- For a record-level change, check an allowed record and another synthetic
  user's record. Check list and search results if the same rule applies.
- For a browser request that changes state, verify session and CSRF behavior.
- When changing roles or deactivating an account, test what happens to an
  already-signed-in session. The code reviewed maps roles at sign-in, so
  verify whether the change takes effect before the user signs in again.
