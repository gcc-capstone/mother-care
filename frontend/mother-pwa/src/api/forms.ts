import type { AssignedForm, FormAnswers } from '../types'
import { mockResponse } from './http'

const mockAssignedForms: AssignedForm[] = [
  {
    assignmentId: 'a1',
    dueDate: '2026-12-05',
    status: 'Assigned',
    form: {
      id: 'f1',
      title: 'Intake check-in',
      description: 'A few questions to see how you are doing.',
      questions: [
        { id: 'q1', label: 'How are you feeling this week?', type: 'longText', required: true },
        { id: 'q2', label: 'Do you have enough diapers?', type: 'yesNo', required: true },
      ],
    },
  },
]

/** Forms assigned to the signed-in mother */
export function getMyForms(): Promise<AssignedForm[]> {
  // TODO(backend): return getJson<AssignedForm[]>('/me/forms')
  return mockResponse(mockAssignedForms)
}

/** One assigned form, with its questions, for the fill-out page */
export function getMyForm(assignmentId: string): Promise<AssignedForm | undefined> {
  // TODO(backend): return getJson<AssignedForm>(`/me/forms/${assignmentId}`)
  return mockResponse(mockAssignedForms.find((a) => a.assignmentId === assignmentId))
}

/** Submit the mother's answers for an assigned form */
export function submitForm(assignmentId: string, answers: FormAnswers): Promise<void> {
  // TODO(backend): return sendJson<void>(`/me/forms/${assignmentId}/responses`, 'POST', { answers })
  console.log('Mock submit', assignmentId, answers)
  return mockResponse(undefined)
}