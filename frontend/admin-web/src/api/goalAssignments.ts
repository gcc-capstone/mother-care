import { getJson, sendJson } from './http'

export interface GoalAssignmentOptions {
  parents: { id: string; name: string }[]
  templates: { id: number; name: string }[]
}

export function getGoalAssignmentOptions(): Promise<GoalAssignmentOptions> {
  return getJson<GoalAssignmentOptions>('/goal-assignment-options')
}

interface AssignedGoal {
  id: number
  title: string
  description: string
  dueDate: string
  completed: boolean
}

export function assignPremadeGoal(parentId: string, templateId: number, dueDate: string): Promise<AssignedGoal> {
  return sendJson<AssignedGoal>(`/mothers/${parentId}/goals`, 'POST', { templateId, dueDate })
}
