import { useEffect, useState } from 'react'
import { Page } from '../components/Page'
import { getForms } from '../api/forms'
import type { Form } from '../types'
import { Link } from 'react-router-dom'

export default function Forms() {
  //the forms, loading state, and error state
  const [forms, setForms] = useState<Form[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  // load all the forms
  useEffect(() => {
    getForms()
      .then((data) => setForms(data))
      .catch(() => setError('Could not load forms.'))
      .finally(() => setLoading(false))
  }, [])

  return (
    <Page
      title="Forms"
      action={
        <Link to="/forms/new" className="rounded-lg bg-brand px-4 py-2 text-sm font-semibold text-white hover:bg-accent">
          New form +
        </Link>
      }
    >
      {/* Error and loading states */}
      {error && <p className="text-red-700">{error}</p>}
      {loading && <p className="text-muted">Loading…</p>}

      {/* No forms yet */}
      {!loading && !error && forms.length === 0 && (
        <p className="text-muted">No forms yet.</p>
      )}

      {/* One card per form */}
      <ul className="space-y-3">
        {forms.map((form) => (
          <li key={form.id} className="rounded-lg border border-line bg-white p-4">
            <p className="font-semibold">{form.title}</p>
            <p className="mt-1 text-sm">{form.description}</p>
            <p className="mt-2 text-sm text-muted">
              {form.questions.length} {form.questions.length === 1 ? 'question' : 'questions'}
            </p>
            <Link to={`/forms/${form.id}`} className="mt-3 inline-block font-semibold text-accent underline">
              Edit
            </Link>
            <Link to={`/forms/${form.id}/assign`} className="ml-4 mt-3 inline-block font-semibold text-accent underline">
              Assign
            </Link>
          </li>
        ))}
      </ul>
    </Page>
  )
}