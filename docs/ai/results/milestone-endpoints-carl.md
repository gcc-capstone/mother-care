# Resource endpoints — milestone-endpoints-carl

- Revision: working-tree changes on `milestone-endpoints-carl`, based on `501c5ea`.
- Scope: resource reads and creation using the existing backend `Resource` model and repository.
- Routes: `GET /mother-care/api/v1/resources`, `GET /mother-care/api/v1/resources/{id}`, and `POST /mother-care/api/v1/resources`. Missing resources produce HTTP 404.
- Creation accepts `CreateResourceRequest` with backend fields and no client-provided ID. Requires a nonblank name and nonempty category/county arrays without nulls; validates existing field length limits and rejects null hours entries. Returns 201 with the saved resource and its Location URL.
- User explicitly approved the Admin-only POST matcher in `KeycloakSecurityConfig` during this session. GET access, sessions, CSRF configuration, schema, and frontends are unchanged.

## Verification

- Environment: local Linux, OpenJDK 21.0.13.1, Gradle wrapper 9.8.2, offline dependencies.
- From `backend/MotherCare/`: `bash ./gradlew test --tests 'org.FamilyLifeNetwork.MotherCare.resource.ResourceServiceTests' --tests 'org.FamilyLifeNetwork.MotherCare.auth.ResourceEndpointTests' --offline --no-daemon` — passed; 13 tests, zero failures/errors. Java main and test sources compiled successfully.
- Service tests mock the repository: list reads, existing/missing IDs, creation field mapping, generated ID handling, and invalid input rejected before saving.
- MockMvc tests load the actual security configuration with synthetic sessions and mock persistence/identity dependencies: Admin POST returns 201 and Location; Mother, authenticated user without app roles, and anonymous POST are denied; missing CSRF is denied; invalid enum returns 400; Mother GET remains allowed.
- The web tests mock AutoAuth customizers and exercise Spring's default CSRF behavior. They do not verify the real AutoAuth integration, Keycloak login, or role revocation in an existing session. No backend application startup or database access occurred during these checks.
- `git diff --check` — passed.

## Remaining milestone work

- Live HTTP integration, real authentication, and PostgreSQL persistence are unverified. Local container startup failed because the existing `resources.id` is UUID without a generated default and `category` is a scalar string, conflicting with the backend model's numeric identity ID and category array. Metadata was inspected in local database `mother_care`, Docker volume `mothercare_postgres_data`; no repair/reset was performed.
- Read endpoints return the backend model, including `notes`; field visibility needs confirmation before production use.
- Frontend resource APIs remain mocked.
- Resource updates, goals, and assignment integration remain outside this change.
