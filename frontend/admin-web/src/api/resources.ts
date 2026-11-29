import type { Resource } from '../types'
import { mockResponse } from './http'

const mockResources: Resource[] = [
  { id: 'r1', name: 'Diaper Bank', organization: "Sparrow's Nest", description: 'Free diapers and wipes each month.', category: 'Baby supplies', address: '123 Main St' },
  { id: 'r2', name: 'WIC Office', organization: 'County Health Dept.', description: 'Nutrition help for moms and babies.', category: 'Food', address: '45 Market St' },
]

export function getResources(): Promise<Resource[]> {
  // TODO(backend): return getJson<Resource[]>('/resources')
  return mockResponse(mockResources)
}

export function createResource(resource: Omit<Resource, 'id'>): Promise<Resource> {
  // TODO(backend): return sendJson<Resource>('/resources', 'POST', resource)
  return mockResponse({ ...resource, id: crypto.randomUUID() })
}