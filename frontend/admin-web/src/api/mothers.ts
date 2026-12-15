import type { Mother } from '../types'
import { getJson } from './http'

// The mothers an admin can assign forms to (only their id and name)
export function getMothers(): Promise<Mother[]> {
  return getJson<Mother[]>('/forms/mother-options')
}