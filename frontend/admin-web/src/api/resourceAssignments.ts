import { getJson, sendJson } from './http'

export interface ResourceAssignmentOptions {
  parents: { id: string; name: string }[]
  resources: { id: number; name: string }[]
}

export function getResourceAssignmentOptions(): Promise<ResourceAssignmentOptions> {
  return getJson<ResourceAssignmentOptions>('/resource-assignment-options')
}

interface ResourceAssignment {
  id: number
  resourceId: number
  resourceName: string
  assignedAt: string
}

export function assignResource(parentId: string, resourceId: number): Promise<ResourceAssignment> {
  return sendJson<ResourceAssignment>(`/mothers/${parentId}/resource-assignments`, 'POST', { resourceId })
}
