import type { Mother } from '../types'
import { mockResponse } from './http'

// Made-up mothers for testing (not real people)
const mockMothers: Mother[] = [
  { id: 'm1', name: 'Jan Smith' },
  { id: 'm2', name: 'Amy Adams' },
]

export function getMothers(): Promise<Mother[]> {
  return mockResponse(mockMothers)
}