import type { AssignedForm, FormAnswers } from '../types'
import { getJson, sendJson } from './http'

/** Forms assigned to the signed-in mother */
export function getMyForms(): Promise<AssignedForm[]> {
  return getJson<AssignedForm[]>('/me/forms')
}

/** One assigned form, with its questions, for the fill-out page */
export function getMyForm(assignmentId: string): Promise<AssignedForm | undefined> {
  return getJson<AssignedForm>(`/me/forms/${assignmentId}`)
}

/** Submit the mother's answers for an assigned form */
export function submitForm(assignmentId: string, answers: FormAnswers): Promise<void> {
  return sendJson<void>(`/me/forms/${assignmentId}/responses`, 'POST', { answers })
}