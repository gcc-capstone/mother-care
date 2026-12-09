# Cloudflare Pages configuration for both frontends

## Change

- Add app-local Wrangler configs for [Mother PWA](../../../frontend/mother-pwa/wrangler.jsonc) and [Admin Web](../../../frontend/admin-web/wrangler.jsonc). Each points Pages at its Vite `dist` directory. Both apps use React Router 7 in the browser and rely on Pages to serve `index.html` for direct navigation to routes such as `/forms`.
- The deployment guide lists the two project names, app roots, build command, output directory, Node version used for validation, and API origin setting. [Cloudflare Pages build settings](../DEPLOYMENT-ARCHITECTURE.md#cloudflare-pages-build-settings)

## Validation

- **Change** — [PR #69](https://github.com/gcc-capstone/mother-care/pull/69), `feature/wrangler-cloudflare` into `main`.
- **Tested revision** — `d57d9c11164e10ab1b03b4cbe26c2592fb94bb99` with both uncommitted Wrangler configs copied into an isolated source tree. The documentation was reviewed in the working checkout.
- **Environment** — WSL2, Node `24.21.0`, npm `11.19.0`, and Wrangler `4.150.0`. Both configs use compatibility date `2026-10-13`, which the local runtime supports.
- **Synthetic inputs** — `VITE_API_BASE_URL=https://api.example.test`. The checks used static builds and HTTP requests to loopback. No accounts or records were required.
- **Review result** — No blocking findings for the configuration change. The Mother PWA clean install reported a deprecation warning for existing transitive build dependency `glob@11.1.0` through Workbox. The install, build, and lint still passed.

| Scenario | Expected | Observed | Status | Evidence |
| --- | --- | --- | --- | --- |
| Mother PWA clean install, build, and lint | Lockfile installs successfully and Vite emits `dist/index.html` plus PWA assets. | Install, build, and lint exited successfully. The built JavaScript contained the synthetic API origin. | Pass | `npm ci`, `npm run build`, `npm run lint`, bundle inspection |
| Admin Web clean install, build, and lint | Lockfile installs successfully and Vite emits `dist/index.html`. | Install, build, and lint exited successfully. The built JavaScript contained the synthetic API origin. | Pass | `npm ci`, `npm run build`, `npm run lint`, bundle inspection |
| Direct navigation in both apps | `/` and `/forms` each serve the corresponding built app shell. | Each route returned HTTP 200 with the contents of that app's `dist/index.html`. Both outputs lacked a top-level `404.html`. | Pass | Local `wrangler pages dev` launched from each app root without an explicit asset directory |
| Static assets in both apps | Pages serves each build's CSS, JavaScript, and favicon. Mother PWA also serves its manifest and service worker. | All requested assets returned HTTP 200 and matched the generated files byte for byte. | Pass | Local `wrangler pages dev` HTTP checks |
| Hosted Pages builds and portal sign-in | Each hosted preview builds, serves `/forms`, and reaches the intended API. Both roles can sign in through their portal on production-style hostnames. | Live Pages project settings, CORS, session cookies, and Keycloak redirects await verification. | Not run | Requires an approved preview and synthetic accounts |

## Review and rollout

- Verify the Pages project names against the dashboard and use each app's documented root, build command, and API origin. These source changes add hosting configuration and documentation. Live configuration and deployment require separate approval under [AGENTS.md](../../../AGENTS.md).
- Before production rollout, verify `/forms` and the Mother PWA assets on the approved preview. Use production-style hostnames to check both synthetic portal sign-ins, API access, and the existing session-cookie behavior. [Deployment verification](../DEPLOYMENT-ARCHITECTURE.md#what-to-verify-before-production)
