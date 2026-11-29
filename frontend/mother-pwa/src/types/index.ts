export interface Resource {
  id: string
  name: string
  organization: string
  description: string
  category: string
  address: string
}

export interface Goal {
  id: string
  motherId: string
  title: string
  description: string
  dueDate: string // ISO date, e.g. "2026-12-15"
  status: 'Active' | 'Completed'
}

export type QuestionType = 'shortText' | 'longText' | 'yesNo' | 'multipleChoice'

export interface FormQuestion {
  id: string
  label: string
  type: QuestionType
  required: boolean
  options?: string[] // only for multipleChoice
}

export interface Form {
  id: string
  title: string
  description: string
  questions: FormQuestion[]
}

export interface FormAssignment {
  id: string
  formId: string
  motherId: string
  dueDate: string
  status: 'Assigned' | 'Completed'
}

/** A form assigned to the signed-in mother, with the form's questions included */
export interface AssignedForm {
  assignmentId: string
  form: Form
  dueDate: string
  status: 'Assigned' | 'Completed'
}

/** A mother's answers to a form, keyed by question id, e.g. { q1: 'Good', q2: 'yes' } */
export type FormAnswers = Record<string, string>