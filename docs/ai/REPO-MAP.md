# MotherCare repository map

Paths are relative to the repository root unless a section says otherwise.
The WSL checkout is `/home/jotsmullen/capstone/mother-care`. The repository
layout below was checked against tracked files at commit `00f1960`.

## Applications and build roots

| Area | Path | What to use it for |
| --- | --- | --- |
| Admin Web | `frontend/admin-web/` | Staff-facing production implementation. Start at `src/App.tsx` to trace current routes and guards. |
| Mother PWA | `frontend/mother-pwa/` | Mother-facing production implementation. Start at `src/App.tsx` to trace current routes and guards. |
| Backend | `backend/MotherCare/` | Spring Boot Gradle project. See `build.gradle`, `settings.gradle`, and `gradlew`. |
| UI prototype | `ui-prototype/admin-web/`, `ui-prototype/mother-pwa/` | Start here to see the intended frontend design. Open the matching app and trace its `src/App.tsx` to find the screen, layout, navigation, and interactions. |
| Prototype usability tasks | `ui-prototype/shared/usability/taskDefinitions.ts` | Historical task definitions from the November review. Check each scenario against the current frontend before reusing it. |
| CI and deployment | GitHub Actions and team deployment configuration | No workflows were tracked under `.github/workflows/` at `00f1960`. GitHub returned no Actions runs for the PR #56 head’s pull-request event or the merge commit’s push event. Required checks and deployment remain unverified. |

## Which source to use

- For how a frontend screen should look and flow, start in `ui-prototype/`.
  Check the matching route in the relevant app and compare it with the
  latest confirmed design decisions and client feedback.
- For what users can do today and where to implement changes, inspect
  `frontend/` and follow the backend contract for data and permissions.
  When a prototype flow and active app differ, identify what was agreed and
  what remains to be implemented.
- The prototype uses local demo state. Verify persistence, authentication,
  and permissions in the active apps and backend.

## Active stack

| Area | What the repo declares | Source |
| --- | --- | --- |
| Java | Java 21 toolchain | `backend/MotherCare/build.gradle` |
| Spring Boot | `4.1.2` via the Gradle plugin | `backend/MotherCare/build.gradle` |
| Spring modules | Web MVC, Data JPA, Security OAuth2 Client | `backend/MotherCare/build.gradle` |
| Database driver | PostgreSQL at runtime | `backend/MotherCare/build.gradle` |
| Backend test dependencies | Data JPA and Web MVC test starters | `backend/MotherCare/build.gradle` |
| Frontend tooling | Separate npm lockfiles, Vite, TypeScript build, and ESLint | `frontend/admin-web/` and `frontend/mother-pwa/` |

The dependency list tells us what the applications can use. Inspect source
and configuration to establish which features are actually used and how.
Verify the versions in the current checkout before researching new Spring
features or recommending a dependency.

## Frontend commands

Run these from the repository root. Both active app builds and lint checks
passed in WSL with the app trees matching PR #56's merge commit `5aed0f9`.

| Task | Command |
| --- | --- |
| Start Admin Web locally | `npm --prefix frontend/admin-web run dev` |
| Build Admin Web | `npm --prefix frontend/admin-web run build` |
| Lint Admin Web | `npm --prefix frontend/admin-web run lint` |
| Start Mother PWA locally | `npm --prefix frontend/mother-pwa run dev` |
| Build Mother PWA | `npm --prefix frontend/mother-pwa run build` |
| Lint Mother PWA | `npm --prefix frontend/mother-pwa run lint` |
| View the Admin Web design | `npm --prefix ui-prototype run dev:admin` |
| View the Mother PWA design | `npm --prefix ui-prototype run dev:mother` |
| Check prototype usability logic | `npm --prefix ui-prototype run test:usability` |

Both active build scripts run `tsc -b` before the Vite build. Neither active
frontend manifest declares a `test` script. The prototype usability tests
passed on Node 24 at `00f1960`. The prototype dev scripts use the same default
ports as the active apps. Stop the corresponding dev server or choose a
different port when comparing them side by side.

## Backend entry points and configuration

Paths in this table are relative to `backend/MotherCare/`.

| Area | Path | What to use it for |
| --- | --- | --- |
| Spring Boot entry point | `src/main/java/org/FamilyLifeNetwork/MotherCare/MotherCareApplication.java` | Trace application startup and configuration. |
| Runtime configuration | `src/main/resources/application.properties` | Inspect persistence, OAuth, and local startup settings. |
| Docker Compose files | `docker-compose.local.yml`, `docker-compose.yml` | Verify the services, ports, and database target for each configuration before running it. |
| Local setup | `scripts/dev-setup.sh`, `README.md` | Setup requirements and commands. Compose uses separate PostgreSQL services for the app and Keycloak. |
| Backend test class | `src/test/java/org/FamilyLifeNetwork/MotherCare/MotherCareApplicationTests.java` | Contains the Spring context startup test. |
| Test configuration | `src/test/resources/application-test.properties` | Check the settings used with the `test` profile. |

### Commands from `backend/MotherCare/`

| Task | Command | What it covers |
| --- | --- | --- |
| Build and test without Compose | `bash scripts/dev-setup.sh --build-only` | Documented wrapper entry point. Uses JDK 21 and runs the Gradle clean build. |
| Start the local stack | `bash scripts/dev-setup.sh` | Documented setup entry point. Creates or reuses local configuration, builds, and starts the backend, Keycloak, and two PostgreSQL services. Check the effective database targets first. |
| Run backend tests | `bash ./gradlew test` | Wrapper entry point. The equivalent `gradle test --offline --no-daemon` passed with JDK 21 and Gradle 9.8.2 against the merge revision. |
| Build the backend JAR | `bash ./gradlew bootJar` | Wrapper entry point. The equivalent `gradle bootJar --offline --no-daemon` passed with the same toolchain. |

The default local setup uses backend port 8080 and Keycloak port 8081.
The PR #56 check used an isolated Compose project and overrides. The
unmodified setup script was inspected during that check.

## End-to-end checks

Use the [Cross-app Journey workflow](workflows/cross-app-journey/CONTEXT.md)
for the active apps and the [Testing workflow](workflows/testing/CONTEXT.md)
to choose checks and record evidence. For a shared sign-in change, verify
both portal entry points with synthetic accounts through Keycloak and the
Spring backend. Use the [PR #56 validation record](results/pr-56.md) for a
worked example, including checks that still need a different environment.

## Database behavior at startup and during tests

- `src/main/resources/application.properties` sets
  `spring.jpa.hibernate.ddl-auto=create` and runs SQL initialization at startup.
  When this setting is effective, Hibernate recreates the schema, which can
  drop existing application data. Verify environment overrides and database
  target before starting the backend.
- `MotherCareApplicationTests.contextLoads` starts Spring with the `test`
  profile and mocks OAuth client registration. The verified run used
  in-memory H2 (`jdbc:h2:mem:mother_care`) and inherited
  `spring.jpa.hibernate.ddl-auto=create`. Check for overrides before
  repeating this run. The check does not exercise PostgreSQL, a real
  Keycloak login, or the local-user insert.
- The Compose backend connects to the `db` service using
  `SPRING_DATASOURCE_URL`. Keycloak connects to the separate `keycloak-db`
  service. Inspect effective Compose service settings and volume names
  before starting either stack. The deployment database remains unverified.
- The tracked paths inspected so far did not show conventional migration
  or changelog directories. Verify how the deployed schema is managed
  before proposing a migration.
- Follow `AGENTS.md` before starting the backend, running context-loading
  tests, or launching Compose when the run could alter a shared or
  unidentified database.

## Backend details still to verify

See [Deployment architecture](DEPLOYMENT-ARCHITECTURE.md) for the proposed
Cloudflare and OCI layout and what to verify against the live environment.

| Item | What to record once verified |
| --- | --- |
| Deployment | Actual required checks, release commands, target environments, and approval points |
| Schema and migrations | Canonical schema source, migration mechanism, and who applies changes |
| Synthetic fixtures | Location, seed or reset command, and the isolated target it uses |

Record environment variable names here without copying credential values.

## Product and design references

| Source | What to use it for |
| --- | --- |
| `ui-prototype/README.md` | Prototype startup, screen locations, and demo behavior |
| `docs/figma.md` | Linked Figma flow board for design context |
| `docs/meeting-notes.md` | Team feedback, decisions, and open questions |
| `docs/report.md` | Project goals, usability findings, and documented UI Version 2.0 changes |
| November cognitive walkthrough, ER diagram, and PostgreSQL model | Referenced project artifacts. Their earlier cited paths are missing at `00f1960`. The ER diagram and model describe proposals pending confirmation in code or migrations. |
