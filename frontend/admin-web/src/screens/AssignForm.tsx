import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { Page } from '../components/Page'
import { getForm } from '../api/forms'
import { getMothers } from '../api/mothers'
import type { Form, Mother } from '../types'

//style for all the input fields
const inputClass = 'w-full rounded-lg border border-line bg-white px-3 py-2'

export default function AssignForm() {
  // the id of the form being assigned, from the URL
  const { formId = '' } = useParams()

  //the form, the list of mothers, plus loading and error states
  const [form, setForm] = useState<Form>()
  const [mothers, setMothers] = useState<Mother[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  // what the admin picks
  const [motherId, setMotherId] = useState('')
  const [dueDate, setDueDate] = useState('')

  // load the form and the mothers at the same time
  useEffect(() => {
    Promise.all([getForm(formId), getMothers()])
      .then(([formData, motherData]) => {
        setForm(formData)
        setMothers(motherData)
      })
      .catch(() => setError('Could not load this page.'))
      .finally(() => setLoading(false))
  }, [formId])

  const backLink = (
    <Link to="/forms" className="font-semibold text-accent underline">
      ← Back to forms
    </Link>
  )

  // handle loading, error, and not found states
  if (loading) {
    return <Page title="Assign form"><p className="text-muted">Loading…</p></Page>
  }
  if (error) {
    return <Page title="Assign form">{backLink}<p className="text-red-700">{error}</p></Page>
  }
  if (!form) {
    return <Page title="Assign form">{backLink}<p className="text-red-700">This form could not be found.</p></Page>
  }

  return (
    <Page title={`Assign: ${form.title}`}>
      {backLink}

      {/* Pick a mother */}
      <label className="block space-y-1">
        <span className="font-semibold">Mother</span>
        <select className={inputClass} value={motherId} onChange={(e) => setMotherId(e.target.value)}>
          <option value="">Choose a mother</option>
          {mothers.map((mother) => (
            <option key={mother.id} value={mother.id}>
              {mother.name}
            </option>
          ))}
        </select>
      </label>

      {/* Pick a due date */}
      <label className="block space-y-1">
        <span className="font-semibold">Due date</span>
        <input type="date" className={inputClass} value={dueDate} onChange={(e) => setDueDate(e.target.value)} />
      </label>
    </Page>
  )
}