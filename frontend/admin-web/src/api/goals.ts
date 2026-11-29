import type { Goal } from '../types'
import { mockResponse } from './http'

const mockGoals: Goal[] = [
  { id: 'g1', motherId: 'm1', title: 'Schedule pediatrician visit', description: '', dueDate: '2026-12-10', status: 'Active' },
]

export function getGoalsForMother(motherId: string): Promise<Goal[]> {
  // TODO(backend): return getJson<Goal[]>(`/mothers/${motherId}/goals`)
  return mockResponse(mockGoals.filter((g) => g.motherId === motherId))
}

export function assignGoal(goal: Omit<Goal, 'id' | 'status'>): Promise<Goal> {
  // TODO(backend): return sendJson<Goal>('/goals', 'POST', goal)
  return mockResponse({ ...goal, id: crypto.randomUUID(), status: 'Active' })
}