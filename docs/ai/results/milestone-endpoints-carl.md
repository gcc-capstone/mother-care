# Resource and goal endpoints — milestone-endpoints-carl

- PR: [#76](https://github.com/gcc-capstone/mother-care/pull/76).
- Review baseline: PR head `5b69b50`. The original local verification below describes working-tree changes based on `a8eb323`.
- Scope: resource and goal reads, creation, and editing using the existing backend models and repositories.
- Routes: `GET /mother-care/api/v1/resources`, `GET /mother-care/api/v1/resources/{id}`, `POST /mother-care/api/v1/resources`, and `PUT /mother-care/api/v1/resources/{id}`. Missing resources produce HTTP 404.
- Creation accepts `ResourceRequest` (renamed from `CreateResourceRequest` for reuse by editing) with backend fields and no client-provided ID. JSON fields are unchanged. Requires a nonblank name and nonempty category/county arrays without nulls; validates existing field length limits and rejects null hours entries. Returns 201 with the saved resource and its Location URL.
- `updateResource` service validates the full payload, loads the existing resource, copies editable fields, and saves within a transaction. It preserves the ID, clears omitted optional fields, and returns 404 rather than creating a missing resource. PUT returns 200 with the updated resource.
- User explicitly approved the Admin-only POST and PUT matchers in `KeycloakSecurityConfig` during this session. GET access, sessions, CSRF configuration, schema, and frontends are unchanged.

## Goals

- Routes: `GET /mother-care/api/v1/goals`, `GET /mother-care/api/v1/goals/{id}`, `POST /mother-care/api/v1/goals`, and `PUT /mother-care/api/v1/goals/{id}`.
- User explicitly approved Admin-only access for `/mother-care/api/v1/goals` and `/mother-care/api/v1/goals/**`. Mother and other non-Admin accounts cannot read or write goals through these endpoints.
- `GoalController` delegates to `GoalService`, which uses the existing repository's standard JPA methods. No schema/entity edits or changes to the existing native insert query were made.
- `GoalRequest` uses the backend fields: name, category, description, frequency, reminderFrequency, dueDate, assignedDate, and completed. All are required. Text fields must be nonblank and at most 512 characters; category must be a `GoalCategories` enum value. Input dates use `YYYY-MM-DD` and are converted to the entity's existing `Date` fields at midnight UTC. Responses use the existing `Goal` model.
- POST returns 201, the saved goal, and a Location URL. PUT replaces all editable fields and returns 200, preserves the ID, and returns 404 for a missing goal rather than inserting one. No deletion or parent assignment endpoint was added.
- Synthetic POST/PUT example:

```json
{
  "name": "Synthetic goal",
  "category": "HEALTH",
  "description": "Demo description",
  "frequency": "Daily",
  "reminderFrequency": "Weekly",
  "dueDate": "2027-01-15",
  "assignedDate": "2026-12-15",
  "completed": false
}
```

## Author-reported verification

- Environment: local Linux, OpenJDK 21.0.13.1, Gradle wrapper 9.8.2, offline dependencies.
- From `backend/MotherCare/`: `bash ./gradlew test --tests 'org.FamilyLifeNetwork.MotherCare.resource.ResourceServiceTests' --tests 'org.FamilyLifeNetwork.MotherCare.auth.ResourceEndpointTests' --tests 'org.FamilyLifeNetwork.MotherCare.goal.GoalServiceTests' --tests 'org.FamilyLifeNetwork.MotherCare.auth.GoalEndpointTests' --offline --no-daemon` — passed; 41 tests, zero failures/errors. Java main and test sources compiled successfully.
- Service tests mock the repository: list reads, existing/missing IDs, creation field mapping, generated ID handling, and invalid input rejected before saving.
- Update service tests cover all field mappings, ID preservation, clearing optional fields, missing-resource rejection without an insert, and invalid input rejected before loading or mutating an entity.
- MockMvc tests load the actual security configuration with synthetic sessions and mock persistence/identity dependencies: Admin POST returns 201 and Location; Mother, authenticated user without app roles, and anonymous POST are denied; missing CSRF is denied; invalid enum returns 400; Mother GET remains allowed.
- PUT MockMvc checks: Admin receives 200 with the updated resource and passes the path ID and parsed body to the service; Mother/no-role/anonymous sessions are denied; missing CSRF is denied; invalid enum and nonnumeric ID return 400; missing resource returns 404.
- Goal service tests verify lists, lookup, creation, all field mappings, UTC date conversion, ID preservation, completion updates, missing-record handling, and rejecting missing/blank/overlong fields before repository access.
- Goal MockMvc tests use the real goal controller and service with a mocked goal repository: Admin list/detail/create/update, 201 Location, empty list, denied Mother/no-role/anonymous users for all four operations, CSRF requirements, invalid enum/date/text/completion input, invalid IDs, and missing-record responses. Denied requests never reach the repository.
- The web tests mock AutoAuth customizers and exercise Spring's default CSRF behavior. They do not verify the real AutoAuth integration, Keycloak login, or role revocation in an existing session. No backend application startup or database access occurred during these checks.
- `git diff --check` — passed.

## PR review at `5b69b50`

- Static review traced controllers, services, existing repositories, and both portals. No tests, backend startup, or database changes were performed during this review. The [Mother PWA Cloudflare preview](https://github.com/gcc-capstone/mother-care/pull/76/checks) passed at this head; it does not test the Spring backend.
- Before treating the Resource API as usable against an existing database, verify the checked-in model against an isolated copy of the target schema and test catalog reads, create, and update with synthetic data. The author's local mismatch below means mocks alone cannot establish compatibility.
- Before wiring mother-facing catalog reads, confirm the intended audience for each returned field and codify that contract in the response model and tests. Keep referral feedback and staff notes outside the public catalog contract unless explicitly approved.
- The goal routes cover Admin CRUD without delete or parent assignment. The portals still use mock API contracts, so the mother-facing assignment and completion flow remains a separate slice.

## Remaining milestone work

- Live HTTP integration, real authentication, and PostgreSQL persistence are unverified. Local container startup failed because the existing `resources.id` is UUID without a generated default and `category` is a scalar string, conflicting with the backend model's numeric identity ID and category array. Metadata was inspected in local database `mother_care`, Docker volume `mothercare_postgres_data`; no repair/reset was performed.
- Read endpoints return the backend model, including `notes`; field visibility needs confirmation before production use.
- Frontend resource APIs remain mocked.
- Goal parent ownership and assignment integration remain unimplemented: `Goal.java` has no parent/assignment relationship. No `/me/goals` or parent-specific reads are exposed. The parent-facing milestone requirement remains incomplete until that relationship and access rules are agreed and implemented with Christian.
- Goal PostgreSQL mappings and the existing native repository insert method remain unverified; these tests use standard JPA repository mocks. Both frontend goal APIs still use their original mock contracts and screens remain placeholders.
