import type { Form, FormAssignment } from '../types'
import { getJson, mockResponse, sendJson } from './http'

export function getForms(): Promise<Form[]> {
  return getJson<Form[]>('/forms')
}

export function getForm(id: string): Promise<Form | undefined> {
  return getJson<Form>(`/forms/${id}`)
}

// A new form has no id yet, so it's created (POST). Otherwise it's updated (PUT).
export function saveForm(form: Form): Promise<Form> {
  const body = { title: form.title, description: form.description, questions: form.questions }
  if (form.id === '') {
    return sendJson<Form>('/forms', 'POST', body)
  }
  return sendJson<Form>(`/forms/${form.id}`, 'PUT', body)
}

export function assignForm(formId: string, motherId: string, dueDate: string): Promise<FormAssignment> {
  // TODO(backend): return sendJson<FormAssignment>('/form-assignments', 'POST', { formId, motherId, dueDate })
  return mockResponse({ id: crypto.randomUUID(), formId, motherId, dueDate, status: 'Assigned' })
}