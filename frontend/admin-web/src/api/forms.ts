import type { Form, FormAssignment } from '../types'
import { mockResponse } from './http'

const mockForms: Form[] = [
  {
    id: 'f1',
    title: 'Intake check-in',
    description: 'A few questions to see how you are doing.',
    questions: [
      { id: 'q1', label: 'How are you feeling this week?', type: 'longText', required: true },
      { id: 'q2', label: 'Do you have enough diapers?', type: 'yesNo', required: true },
    ],
  },
]

export function getForms(): Promise<Form[]> {
  // TODO(backend): return getJson<Form[]>('/forms')
  return mockResponse(mockForms)
}

export function getForm(id: string): Promise<Form | undefined> {
  // TODO(backend): return getJson<Form>(`/forms/${id}`)
  return mockResponse(mockForms.find((f) => f.id === id))
}

export function saveForm(form: Form): Promise<Form> {
  // Mock only
  const index = mockForms.findIndex((f) => f.id === form.id)
  if (index === -1) {
    mockForms.push(form)
  } else {
    mockForms[index] = form
  }
  return mockResponse(form)
}

export function assignForm(formId: string, motherId: string, dueDate: string): Promise<FormAssignment> {
  // TODO(backend): return sendJson<FormAssignment>('/form-assignments', 'POST', { formId, motherId, dueDate })
  return mockResponse({ id: crypto.randomUUID(), formId, motherId, dueDate, status: 'Assigned' })
}