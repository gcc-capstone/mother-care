# MotherCare backend: local development

Install JDK 21, OpenSSL, and Docker with the Compose plugin, then start Docker.
On Windows, run the script in Git Bash with these tools on PATH, or in WSL with
Docker Desktop's WSL integration enabled. No global Gradle installation is needed.

From this directory:

```bash
bash scripts/dev-setup.sh
```

On first run, the script creates a Git-ignored `.env` with local URLs, random
Keycloak database and admin passwords, and a random client secret. Reruns reuse
the existing file.

It then downloads the pinned Gradle distribution if needed, runs `clean build`
(including tests), builds the backend container, and starts PostgreSQL, Keycloak,
and the backend. First use requires internet access for Gradle, dependencies, and
images.

- Backend: <http://localhost:8080>
- Swagger UI: <http://localhost:8080/swagger-ui/index.html>
- Keycloak admin console: <http://localhost:8081/admin/>

The Keycloak console uses `admin` by default and the `KEYCLOAK_ADMIN_PASSWORD`
from `.env`. Set up application roles and test users in the `mother-care` realm.
Swagger requires the `Admin` role.

The local Compose override allows session cookies over HTTP and configures CORS
for the localhost frontends. Browser requests must include credentials and
bootstrap `/autoauth/csrf` before mutations, then send the returned CSRF header.

## Other commands

```bash
bash scripts/dev-setup.sh --build-only
bash scripts/dev-setup.sh --stop
docker compose -f docker-compose.yml -f docker-compose.local.yml logs -f backend
```

`--build-only` runs Gradle without Docker or a local `.env` file. `--stop`
preserves both databases and the local `.env`.

If the default backend or database port is occupied on first setup, select
alternatives. Keycloak uses host port `8081`.

```bash
BACKEND_PORT=8082 POSTGRES_PORT=5433 bash scripts/dev-setup.sh
```

If you move an existing backend to a different port, update `APP_BASE_URL` and
the valid redirect URI for `mother-care-backend` in Keycloak.

Set `ALLOWED_ORIGINS` to a comma-separated list to replace the default frontend
origins. `POSTGRES_DB`, `POSTGRES_USER`, and `POSTGRES_PASSWORD` can also be set
in the shell. Existing database volumes retain their original credentials; use
the same credentials when restarting them.

For an IDE run, configure the datasource and Keycloak URLs in the run
configuration. Use `KEYCLOAK_INTERNAL_URL=http://localhost:8081` when the backend
runs on the host, and set `AUTH_COOKIE_SECURE=false` for local HTTP.

## Deployment

Use deployment-specific URLs and secrets in production. Serve the application
over HTTPS with Secure cookies.
