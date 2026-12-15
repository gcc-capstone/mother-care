# Resource read endpoints — milestone-endpoints-carl

- Revision: working-tree additions on `milestone-endpoints-carl`, based on `db93856`.
- Scope: add `ResourceService` and `ResourceController` using the existing backend `Resource` model and repository.
- Routes: `GET /mother-care/api/v1/resources` and `GET /mother-care/api/v1/resources/{id}`. Missing resources produce HTTP 404.
- No schema, authentication, authorization configuration, or frontend changes.

## Verification

- Environment: local Linux, OpenJDK 21.0.13.1, Gradle wrapper 9.8.2, offline dependencies.
- From `backend/MotherCare/`: `bash ./gradlew test --tests 'org.FamilyLifeNetwork.MotherCare.resource.ResourceServiceTests' --offline --no-daemon` — passed; four tests, zero failures/errors. Covers populated and empty lists, existing ID, and missing ID.
- Tests mock the repository and do not start Spring or connect to a database. Java main and test sources compiled successfully.
- `git diff --check` — passed.

## Remaining milestone work

- HTTP integration, real authentication, and PostgreSQL persistence are unverified. The endpoints inherit the existing authenticated Mother/Admin access rule and return the backend model, including `notes`; field visibility needs confirmation before production use.
- Frontend resource APIs remain mocked.
- Creation and updates need a separate implementation with approved admin-only authorization. Goals and assignment integration remain outside this change.
