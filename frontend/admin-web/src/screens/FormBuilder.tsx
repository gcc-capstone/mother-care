import { useEffect, useState, type SubmitEvent } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { Page } from '../components/Page'
import { getForm, saveForm } from '../api/forms'
import type { Form, FormQuestion, QuestionType } from '../types'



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
  const [saving, setSaving] = useState(false)
  const [saveError, setSaveError] = useState('')
  const navigate = useNavigate()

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


  // Add a new blank question to the end of the list
  function addQuestion() {
    const newQuestion: FormQuestion = { id: crypto.randomUUID(), label: '', type: 'shortText', required: false }
    setQuestions([...questions, newQuestion])
  }

  // Change one part of one question (its text, type, or required)
  function updateQuestion(id: string, changes: Partial<FormQuestion>) {
    setQuestions(questions.map((q) => (q.id === id ? { ...q, ...changes } : q)))
  }

  // Take one question out of the list
  function removeQuestion(id: string) {
    setQuestions(questions.filter((q) => q.id !== id))
  }


    // Tidy one question before saving: trim its text, keep options only for multiple choice
  function cleanQuestion(question: FormQuestion): FormQuestion {
    const cleaned = { ...question, label: question.label.trim() }
    if (question.type === 'multipleChoice') {
      cleaned.options = (question.options ?? []).map((option) => option.trim()).filter((option) => option !== '')
    } else {
      delete cleaned.options
    }
    return cleaned
  }

  // Runs when the admin presses Save
  function handleSave(e: SubmitEvent) {
    e.preventDefault() // stop the browser from reloading the page
    const cleanedQuestions = questions.map(cleanQuestion)

    // Check the form is complete before saving
    if (title.trim() === '') {
      setSaveError('Give this form a title.')
      return
    }
    if (cleanedQuestions.length === 0) {
      setSaveError('Add at least one question.')
      return
    }
    for (const question of cleanedQuestions) {
      if (question.label === '') {
        setSaveError('Every question needs question text.')
        return
      }
      if (question.type === 'multipleChoice' && (question.options ?? []).length < 2) {
        setSaveError('Multiple choice questions need at least two options.')
        return
      }
    }

    // Put the form together and save it
    const form: Form = {
      id: isNew ? crypto.randomUUID() : formId,
      title: title.trim(),
      description: description.trim(),
      questions: cleanedQuestions,
    }
    setSaveError('')
    setSaving(true)
    saveForm(form)
      .then(() => navigate('/forms'))
      .catch(() => setSaveError('Could not save this form. Please try again.'))
      .finally(() => setSaving(false))
  }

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
      <form onSubmit={handleSave} className="space-y-5">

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

      {/* One box per question */}
      {questions.map((question, index) => (
        <fieldset key={question.id} className="space-y-3 rounded-lg border border-line bg-white p-4">
          <legend className="px-2 font-semibold">Question {index + 1}</legend>

          {/* Question text */}
          <label className="block space-y-1">
            <span>Question text</span>
            <input className={inputClass} value={question.label} onChange={(e) => updateQuestion(question.id, { label: e.target.value })}/>
          </label>

          {/* Answer type */}
          <label className="block space-y-1">
            <span>Answer type</span>
            <select className={inputClass} value={question.type} onChange={(e) => updateQuestion(question.id, { type: e.target.value as QuestionType })}>
              <option value="shortText">Short answer</option>
              <option value="longText">Long answer</option>
              <option value="yesNo">Yes / No</option>
              <option value="multipleChoice">Multiple choice</option>
            </select>
          </label>

          {/* Options, only for multiple choice */}
          {question.type === 'multipleChoice' && (
            <label className="block space-y-1">
              <span>Options (one per line)</span>
              <textarea className={inputClass} rows={3} value={(question.options ?? []).join('\n')} onChange={(e) => updateQuestion(question.id, { options: e.target.value.split('\n') })}/>
            </label>
          )}

          {/* Required checkbox */}
          <label className="flex items-center gap-2">
            <input type="checkbox" checked={question.required} onChange={(e) => updateQuestion(question.id, { required: e.target.checked })}/>
            <span>Required</span>
          </label>

          <button type="button" onClick={() => removeQuestion(question.id)} className="rounded-lg border border-line bg-white px-4 py-2 text-sm font-semibold text-accent hover:bg-sage">
            Remove question
          </button>
        </fieldset>
      ))}

      <button type="button" onClick={addQuestion} className="rounded-lg border border-line bg-white px-4 py-2 text-sm font-semibold text-accent hover:bg-sage">
        Add question +
      </button>
        {saveError && <p role="alert" className="text-red-700">{saveError}</p>}

        <button
          type="submit"
          disabled={saving}
          className="block rounded-lg bg-brand px-4 py-2 text-sm font-semibold text-white hover:bg-accent disabled:opacity-60"
        >
          {saving ? 'Saving…' : 'Save form'}
        </button>
      </form>
    </Page>
  )
}