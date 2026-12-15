import { getJson } from './http'

export interface AssignedGoal {
  id: number
  title: string
  description: string
  dueDate: string
  completed: boolean
}

export function getMyGoals(): Promise<AssignedGoal[]> {
  return getJson<AssignedGoal[]>('/me/goals')
}
