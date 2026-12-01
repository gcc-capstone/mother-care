import type { CurrentUser } from '../types'
import { motherApiFetchV1 } from './authClient'

export async function getCurrentUser(): Promise<CurrentUser | null> {
  const response = await motherApiFetchV1('/auth/me', { cache: 'no-store' })
  if (response.status === 401) return null
  if (!response.ok) throw new Error(`Could not load current user (${response.status})`)
  return response.json() as Promise<CurrentUser>
}
