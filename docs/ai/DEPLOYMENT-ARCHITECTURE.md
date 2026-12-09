# MotherCare deployment architecture

The proposed layout serves the Mother PWA and Admin Web from Cloudflare and
runs Spring Boot, Keycloak, and PostgreSQL on one Oracle Cloud Infrastructure
(OCI) VM. The project domain is `mothercareapp.com`. Cloudflare hosting for the
frontends is the team's tentative plan. The live deployment, subdomains,
Cloudflare project types, and OCI allocation still need confirmation. Source
references below reflect checkout `00f1960`.

## Where each service runs

| Component | Proposed hosting | Example public hostname |
| --- | --- | --- |
| Mother PWA | Cloudflare Pages or Workers Static Assets, serving the Vite build | `app.mothercareapp.com` |
| Admin Web | Cloudflare Pages or Workers Static Assets, serving a separate Vite build | `admin.mothercareapp.com` |
| Spring Boot API | One OCI Ampere A1 Flex VM, reached through a Cloudflare-proxied hostname | `api.mothercareapp.com` |
| Keycloak | Same OCI VM, with its own Cloudflare-proxied hostname | `auth.mothercareapp.com` |
| PostgreSQL | Same OCI VM, with separate application and Keycloak databases | Private access only |

The subdomains above are examples. Each frontend needs
SPA routing so refreshing a URL such as `/forms` loads the app. Two Pages
projects are sufficient for static builds. Workers Static Assets also supports
SPA hosting if the team uses Workers for deployment. [Cloudflare Pages SPA
routing](https://developers.cloudflare.com/pages/configuration/serving-pages/#single-page-application-spa-rendering)
· [Workers React and Vite](https://developers.cloudflare.com/workers/framework-guides/web-apps/react/)

The sizing assumption is roughly 200 mothers per year, with possible repeat
participants. Peak concurrent use matters more than annual enrollment. One VM
should be sufficient for the expected interactive workload. Oracle currently
documents 2 OCPUs and 12 GB of RAM total for Always Free A1 compute. Confirm the
tenancy limits, home-region capacity, and ARM64 image support before relying on
that shape. Add separate services or brokers when a concrete requirement calls
for them. [OCI Always Free resources](https://docs.oracle.com/en-us/iaas/Content/FreeTier/freetier_topic-Always_Free_Resources.htm#compute)

## Cloudflare Pages build settings

Use two Pages projects connected to the same repository. Each app builds
from its own npm lockfile and Wrangler config.

| App | Pages project name in Wrangler | Root directory | Build command | Output directory |
| --- | --- | --- | --- | --- |
| [Mother PWA](../../frontend/mother-pwa/wrangler.jsonc) | `mothercare-mother-pwa` | `frontend/mother-pwa` | `npm run build` | `dist` |
| [Admin Web](../../frontend/admin-web/wrangler.jsonc) | `mothercare-admin-web` | `frontend/admin-web` | `npm run build` | `dist` |

If an existing Pages project uses a different name, reconcile its settings
with the Wrangler file before deploying. Set `VITE_API_BASE_URL` in each
Pages build environment to the public Spring API origin. Vite embeds that
value in the generated JavaScript. To match local validation, set
`NODE_VERSION` to `24.21.0`. [Pages monorepos](https://developers.cloudflare.com/pages/configuration/monorepos/) ·
[Pages build settings](https://developers.cloudflare.com/pages/configuration/build-configuration/) ·
[Pages build image](https://developers.cloudflare.com/pages/configuration/build-image/) ·
[Wrangler configuration](https://developers.cloudflare.com/pages/functions/wrangler-configuration/)

## How requests and sign-in flow

1. Cloudflare serves the frontend. Both builds use `VITE_API_BASE_URL` to
   point to the public Spring API. The fetch clients include credentials and
   obtain a CSRF token from `/autoauth/csrf` for writes.
2. Portal sign-in begins at `/auth/start/mother` or `/auth/start/admin`.
   Spring redirects the browser to Keycloak. The OAuth callback returns to
   Spring at `/login/oauth2/code/keycloak`, and Spring uses a session cookie
   for authenticated API requests.
3. The frontend and API hostnames are different origins on the same HTTPS
   site. Configure credentialed CORS for the two exact frontend origins and
   verify the existing `SameSite=Lax` cookie behavior with both portals.
   Verify that forwarded HTTPS host information produces the public callback
   URL, that Keycloak accepts it, and that Spring sends each user back to the
   intended portal after sign-in.
4. Spring accesses the application database and Keycloak accesses its own
   database over private connections. Serve static assets from Cloudflare's
   cache and bypass caching for authenticated API, sign-in, and CSRF responses.

[Mother PWA API client](../../frontend/mother-pwa/src/api/authClient.ts) ·
[Admin Web API client](../../frontend/admin-web/src/api/authClient.ts) ·
[Spring application configuration](../../backend/MotherCare/src/main/resources/application.properties) ·
[Compose service layout](../../backend/MotherCare/docker-compose.yml) ·
[Identity and access context](domains/identity-access/CONTEXT.md)

## What to verify before production

- Confirm the public hostnames, TLS from Cloudflare to the origin, and private
  database access. The checked-in Compose file publishes the app database
  port for local use. Verify that the production layout keeps PostgreSQL
  private. [Cloudflare DNS proxy](https://developers.cloudflare.com/dns/proxy-status/)
- Use synthetic accounts to check sign-in, portal redirects,
  `/mother-care/api/v1/auth/me`, and a write with CSRF protection in both
  apps. Test production-style hostnames so the browser uses the intended
  cookie and CORS behavior.
- Confirm health monitoring and a tested restore from encrypted backups of
  both databases stored off the VM. The frontend files can remain available
  during an OCI outage. Sign-in and live data depend on the VM. Oracle can
  reclaim idle Always Free instances, and replacement A1 capacity depends on
  regional availability. [OCI capacity and idle reclamation](https://docs.oracle.com/en-us/iaas/Content/FreeTier/freetier_topic-Always_Free_Resources.htm#compute)

Use the [release readiness workflow](workflows/release-readiness/CONTEXT.md)
and [project instructions](../../AGENTS.md) for deployment and approval steps.
Record confirmed hosting choices in [DECISIONS.md](DECISIONS.md) once the team
settles them.
