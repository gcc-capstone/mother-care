import { getJson } from './http'

export interface ResourceAssignment {
  id: number
  resourceId: number
  resourceName: string
  assignedAt: string
}

export function getMyResourceAssignments(): Promise<ResourceAssignment[]> {
  return getJson<ResourceAssignment[]>('/me/resource-assignments')
}
