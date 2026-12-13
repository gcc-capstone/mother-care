import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import { Page } from '../components/Page'
import { getMyForm } from '../api/forms'
import type { AssignedForm } from '../types'

export default function FormDetails() {
  const { assignmentId = '' } = useParams() //gets the ID of the form from the URL

  //states for the assigned form, loading state, and error state
  const [assigned, setAssigned] = useState<AssignedForm>()
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  // load the assigned form
  useEffect(() => {
    getMyForm(assignmentId)
      .then((data) => setAssigned(data))
      .catch(() => setError('Could not load this form.'))
      .finally(() => setLoading(false))
  }, [assignmentId])

  // handle loading, error, and not found states
  if (loading) {
    return <Page title="Form"><p className="text-[var(--muted)]">Loading…</p></Page>
  }
  if (error) {
    return <Page title="Form" back="/forms"><p className="text-[var(--alert)]">{error}</p></Page>
  }
  if (!assigned) {
    return <Page title="Form not found" back="/forms"><p>This form isn't available.</p></Page>
  }

  // get form details from the assigned form
  const form = assigned.form

  return (
    <Page title={form.title} back="/forms">
      <p>{form.description}</p>
      <p className="text-[13px] text-[var(--muted)]">Due {assigned.dueDate}</p>

      {/* Questions */}
      <ol className="flex flex-col gap-3">
        {form.questions.map((question) => (
          <li key={question.id} className="rounded-2xl border border-[var(--border)] bg-white p-4">
            <p className="font-medium text-[var(--ink)]">
              {question.label} {question.required ? '(required)' : '(optional)'}
            </p>
          </li>
        ))}
      </ol>
    </Page>
  )
}