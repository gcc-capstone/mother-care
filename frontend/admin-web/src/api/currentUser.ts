import type { CurrentUser } from '../types'
import { mockResponse } from './http'

/** Who is signed in, or null if nobody is */
export function getCurrentUser(): Promise<CurrentUser | null> {
  // TODO(backend): needs a "current user" endpoint, e.g. GET /auth/me (return null on 401)
  // To test the "no access" screen, change roles to ['Mother']
  return mockResponse({ id: 'dev-admin', username: 'dev-admin', roles: ['Admin'] })
}