// src/api/authClient.ts

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080';
const API_PREFIX = '/mother-care/api/v1';

export const signInUrl = `${API_BASE}/auth/start/mother`

interface CsrfResponse {
    token: string;
    headerName: string;
}

let csrfState: CsrfResponse | null = null;
let csrfPromise: Promise<CsrfResponse> | null = null;

function normalizePath(path: string): string {
    return path.startsWith('/') ? path : `/${path}`;
}

function isMutatingMethod(method?: string): boolean {
    const m = (method ?? 'GET').toUpperCase();
    return !['GET', 'HEAD', 'OPTIONS', 'TRACE'].includes(m);
}

/**
 * fetch and cache crsf token and header
 */
export async function ensureCsrf(force = false): Promise<CsrfResponse> {
    if (csrfState && !force) return csrfState;
    if (csrfPromise && !force) return csrfPromise;
  
    csrfPromise = (async () => {
      const res = await fetch(`${API_BASE}/autoauth/csrf`, {
        method: 'GET',
        credentials: 'include',
        cache: 'no-store',
      });
  
      if (!res.ok) {
        throw new Error(`Failed to fetch CSRF token (${res.status})`);
      }
  
      const data: CsrfResponse = await res.json();
      csrfState = data;
      return data;
    })().finally(() => {
      csrfPromise = null;
    });
  
    return csrfPromise;
  }


/**
 * Runs prior to every request to the backend.
 * 
 * Use this method instead of 'fetch'
 * 
 * @param path 
 * @param init 
 * @returns 
 */
export async function motherApiFetch(path: string, init:RequestInit = {}): Promise<Response> {

    path = normalizePath(path);

    const send = async (): Promise<Response> => {
        const headers = new Headers(init.headers);

        // if its a put patch post etc. make sure you have csrf token
        if (isMutatingMethod(init.method)) {
            const csrf = await ensureCsrf();
            headers.set(csrf.headerName, csrf.token)
        }

        return fetch(`${API_BASE}${path}`, {
            ...init,
            credentials: 'include',
            headers,
        });
    }

    let result: Response;

    try {
        result = await send();
    } catch {
        // error for failure
        throw new Error("This is filler to compile make a real error!!!!!")
    }

    if (result.status === 401) {
        csrfState = null;
        window.dispatchEvent(new Event('auth:session-expired'));
    }

    return result;

}

/**
 * fetch for all mother-care backend endpoints
 */
export function motherApiFetchV1 (path: string, init: RequestInit = {}): Promise<Response> {
    return motherApiFetch(`${API_PREFIX}${path}`, init);
}
