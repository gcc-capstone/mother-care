import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { Page } from '../components/Page'
import { getForm } from '../api/forms'
import type { FormQuestion } from '../types'

//style for all the input fields
const inputClass = 'w-full rounded-lg border border-line bg-white px-3 py-2'

export default function FormBuilder() {
  //"new" for a new form, otherwise the id of the form to edit
  const { formId = 'new' } = useParams()
  const isNew = formId === 'new'

  // the form's parts, plus loading and error states
  const [title, setTitle] = useState('')
  const [description, setDescription] = useState('')
  const [questions, setQuestions] = useState<FormQuestion[]>([])
  const [loading, setLoading] = useState(!isNew)
  const [error, setError] = useState('')

  // when editing, load the existing form and fill in the boxes
  useEffect(() => {
    if (isNew) return
    getForm(formId)
      .then((form) => {
        if (!form) {
          setError('This form could not be found.')
          return
        }
        setTitle(form.title)
        setDescription(form.description)
        setQuestions(form.questions)
      })
      .catch(() => setError('Could not load this form.'))
      .finally(() => setLoading(false))
  }, [formId, isNew])

  const backLink = (
    <Link to="/forms" className="font-semibold text-accent underline">
      ← Back to forms
    </Link>
  )

  if (loading) {
    return <Page title="Form"><p className="text-muted">Loading…</p></Page>
  }
  if (error) {
    return <Page title="Form">{backLink}<p className="text-red-700">{error}</p></Page>
  }

  return (
    <Page title={isNew ? 'New form' : 'Edit form'}>
      {backLink}

      {/* Title */}
      <label className="block space-y-1">
        <span className="font-semibold">Form title</span>
        <input
          className={inputClass}
          value={title}
          onChange={(e) => setTitle(e.target.value)}
          placeholder="For example: Monthly check-in"
        />
      </label>

      {/* Description */}
      <label className="block space-y-1">
        <span className="font-semibold">Description</span>
        <textarea
          className={inputClass}
          rows={2}
          value={description}
          onChange={(e) => setDescription(e.target.value)}
        />
      </label>

      <p className="text-muted">{questions.length} questions so far.</p>
    </Page>
  )
}