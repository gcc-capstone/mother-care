# Cloudflare Workers configuration for both frontends

## Change

- Configure [Mother PWA](../../../frontend/mother-pwa/wrangler.jsonc) and [Admin Web](../../../frontend/admin-web/wrangler.jsonc) for `wrangler deploy`. Each Worker serves its Vite `dist` directory and uses the SPA fallback for direct navigation to React Router 7 routes such as `/forms`.
- The deployment guide lists Worker names, app roots, build and deploy commands, and the API origin setting. [Cloudflare Workers build settings](../DEPLOYMENT-ARCHITECTURE.md#cloudflare-workers-build-settings)

## Validation

- **Change** — Workers follow-up to the original Pages configuration in [PR #69](https://github.com/gcc-capstone/mother-care/pull/69).
- **Tested revision** — `eea7476` plus the Workers configs. The frontend trees at the fix base `03e761d` match the tested frontend trees.
- **Environment** — WSL2, Node `24.21.0`, npm `11.19.0`, and Wrangler `4.150.0`. Both configs use compatibility date `2026-10-13`, which the local runtime supports.
- **Synthetic inputs** — `VITE_API_BASE_URL=https://api.example.test`. The checks used static builds and HTTP requests to loopback. No accounts or records were required.
- **Review result** — Both Workers dry runs found `dist` and reached the upload plan. The earlier Pages review verified clean installs for both unchanged lockfiles and recorded an existing transitive `glob@11.1.0` deprecation warning for Mother PWA.

| Scenario | Expected | Observed | Status | Evidence |
| --- | --- | --- | --- | --- |
| Mother PWA build and lint | Vite emits `dist/index.html` and the PWA assets. | Build and lint passed. The JavaScript contained the synthetic API origin. | Pass | `npm run build`, `npm run lint`, bundle inspection |
| Admin Web build and lint | Vite emits `dist/index.html`. | Build and lint passed. The JavaScript contained the synthetic API origin. | Pass | `npm run build`, `npm run lint`, bundle inspection |
| Workers deploy validation | Wrangler reads each app's asset directory. | Dry runs succeeded and read 9 files for Mother PWA and 5 for Admin Web. | Pass | `wrangler deploy --dry-run` from each app root |
| Direct navigation and static assets | `/` and `/forms` serve the app shell. Both sites serve their favicon, and Mother PWA serves its manifest and service worker. | The requested paths returned HTTP 200 and matched the corresponding build files. | Pass | Local `wrangler dev --local` HTTP checks |
| Hosted Workers builds and portal sign-in | Each hosted preview builds, serves `/forms`, and reaches the intended API. Both roles can sign in through their portal on production-style hostnames. | Live Worker project settings, CORS, session cookies, and Keycloak redirects await verification. | Not run | Requires an approved preview and synthetic accounts |

## Review and rollout

- Verify the Worker names against the dashboard and use each app's documented root, build and deploy commands, and API origin. Live configuration and deployment require separate approval under [AGENTS.md](../../../AGENTS.md).
- Before production rollout, verify `/forms` and the Mother PWA assets on the approved preview. Use production-style hostnames to check both synthetic portal sign-ins, API access, and the existing session-cookie behavior. [Deployment verification](../DEPLOYMENT-ARCHITECTURE.md#what-to-verify-before-production)
