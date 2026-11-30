/**
 * Shared helpers for talking to the backend.
 * Every file in src/api uses these instead of calling fetch directly.
 */
import { motherApiFetchV1 } from './authClient'

// Getting JSON from the backend: GET
export async function getJson<T>(path: string): Promise<T> {
  const res = await motherApiFetchV1(path)
  if (!res.ok) throw new Error(`GET ${path} failed (${res.status})`)
  return res.json() as Promise<T>
}

// Sending JSON to the backend: POST, PUT, PATCH
export async function sendJson<T>(path: string, method: 'POST' | 'PUT' | 'PATCH', body: unknown): Promise<T> {
  const res = await motherApiFetchV1(path, {
    method,
    headers: { 'Content-Type': 'application/json' }, // tells the backend the body is JSON
    body: JSON.stringify(body),
  })
  if (!res.ok) throw new Error(`${method} ${path} failed (${res.status})`)
  return res.json() as Promise<T>
}

// Fake Backend for now
export function mockResponse<T>(data: T, delayMs = 300): Promise<T> {
  return new Promise((resolve) => setTimeout(() => resolve(structuredClone(data)), delayMs))
}