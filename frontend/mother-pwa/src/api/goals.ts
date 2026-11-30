import type { Goal } from '../types'
import { mockResponse } from './http'

const mockGoals: Goal[] = [
  { id: 'g1', motherId: 'me', title: 'Schedule pediatrician visit', description: 'Call to book the 2-month checkup.', dueDate: '2026-12-10', status: 'Active' },
]

/** Goals assigned to the signed-in mother */
export function getMyGoals(): Promise<Goal[]> {
  // TODO(backend): return getJson<Goal[]>('/me/goals')
  return mockResponse(mockGoals)
}