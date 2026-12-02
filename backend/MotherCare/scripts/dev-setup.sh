#!/usr/bin/env bash
set -euo pipefail

project_dir="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$project_dir"

usage() {
  cat <<'EOF'
Usage: bash scripts/dev-setup.sh [--build-only|--stop|--help]

Default: create local .env settings if needed, test/build the application,
and start the backend, PostgreSQL, and Keycloak with Docker Compose.
Requires JDK 21 and Docker with Compose. Creating .env requires OpenSSL.
Run from Bash (Git Bash or WSL on Windows).

  --build-only  Test and build without Docker or .env.
  --stop        Stop the local containers and preserve database data.

Optional environment: BACKEND_PORT (8080), POSTGRES_PORT (5432),
POSTGRES_DB, POSTGRES_USER, POSTGRES_PASSWORD, ALLOWED_ORIGINS.
EOF
}

fail() { printf 'Error: %s\n' "$*" >&2; exit 1; }
require() { command -v "$1" >/dev/null 2>&1 || fail "Install $1 and make it available on PATH."; }

prepare_local_env() (
  [[ ! -e .env && ! -L .env ]] || exit 0

  require openssl
  umask 077
  env_tmp="$(mktemp .env.XXXXXX)"
  trap 'rm -f -- "$env_tmp"' EXIT

  keycloak_db_password="$(openssl rand -hex 32)"
  keycloak_admin_password="$(openssl rand -hex 32)"
  keycloak_client_secret="$(openssl rand -hex 32)"
  backend_port="${BACKEND_PORT:-8080}"

  cat >"$env_tmp" <<EOF
BACKEND_PORT=$backend_port
POSTGRES_PORT=${POSTGRES_PORT:-5432}
APP_BASE_URL=http://localhost:$backend_port
KEYCLOAK_PUBLIC_URL=http://localhost:8081
KEYCLOAK_INTERNAL_URL=http://keycloak:8080
KEYCLOAK_DB_PASSWORD=$keycloak_db_password
KEYCLOAK_ADMIN_PASSWORD=$keycloak_admin_password
KEYCLOAK_CLIENT_SECRET=$keycloak_client_secret
MOTHERCARE_POST_LOGIN_URL=http://localhost:5173
MOTHERCARE_ADMIN_URL=http://localhost:5174
EOF

  mv -nT -- "$env_tmp" .env || [[ -e .env || -L .env ]] || fail 'Could not create .env.'
  if [[ ! -e "$env_tmp" ]]; then
    printf 'Created local .env settings.\n'
  fi
)

mode="${1:-up}"
[[ $# -le 1 ]] || { usage >&2; exit 1; }
case "$mode" in
  --help|-h) usage; exit 0 ;;
  up|--build-only|--stop) ;;
  *) usage >&2; exit 1 ;;
esac

compose=(docker compose -f docker-compose.yml -f docker-compose.local.yml)
if [[ "$mode" == up || "$mode" == --stop ]]; then
  require docker
  docker compose version >/dev/null || fail 'Install the Docker Compose plugin.'
  docker info >/dev/null 2>&1 || fail 'Start Docker and ensure your user can access its daemon.'
fi
if [[ "$mode" == --stop ]]; then
  "${compose[@]}" down
  exit 0
fi

require java
require javac
java_version="$(javac -version 2>&1)"
[[ "$java_version" == 'javac 21' || "$java_version" == 'javac 21.'* ]] || fail "JDK 21 is required; found $java_version. Set JAVA_HOME and PATH to JDK 21."

if [[ "$mode" == up ]]; then
  prepare_local_env
fi

# Invoke via Bash because the wrapper may not have its executable bit on checkout.
bash ./gradlew --no-daemon clean build
[[ "$mode" != --build-only ]] || exit 0

# Keycloak's first startup includes server augmentation and database initialization.
"${compose[@]}" up --build --detach --wait --wait-timeout 300
backend_address="$("${compose[@]}" port backend 8080)"
backend_port="${backend_address##*:}"
printf '\nBackend: http://localhost:%s\nSwagger: http://localhost:%s/swagger-ui/index.html\n' "$backend_port" "$backend_port"
printf 'Logs: docker compose -f docker-compose.yml -f docker-compose.local.yml logs -f backend\n'
printf 'Stop: bash scripts/dev-setup.sh --stop\n'
