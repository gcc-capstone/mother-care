import { useEffect, useState, type SubmitEvent } from 'react'
import { Link, useParams } from 'react-router-dom'
import { Page } from '../components/Page'
import { assignForm, getForm } from '../api/forms'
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

  // assigning, assign error, and whether it worked
  const [assigning, setAssigning] = useState(false)
  const [assignError, setAssignError] = useState('')
  const [assigned, setAssigned] = useState(false)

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
  
  // Runs when the admin presses Assign
  function handleAssign(e: SubmitEvent) {
    e.preventDefault() // stop the browser from reloading the page

    // Check both choices were made
    if (motherId === '') {
      setAssignError('Choose a mother.')
      return
    }
    if (dueDate === '') {
      setAssignError('Choose a due date.')
      return
    }

    // Send the assignment
    setAssignError('')
    setAssigning(true)
    assignForm(formId, motherId, dueDate)
      .then(() => setAssigned(true))
      .catch(() => setAssignError('Could not assign this form. Please try again.'))
      .finally(() => setAssigning(false))
  }

  // Clear the choices so the same form can be assigned to someone else
  function assignAnother() {
    setAssigned(false)
    setMotherId('')
    setDueDate('')
  }

  const backLink = (
    <Link to="/forms" className="font-semibold text-accent underline">
      ← Back to forms
    </Link>
  )

  //handle loading, error, and not found states
  if (loading) {
    return <Page title="Assign form"><p className="text-muted">Loading…</p></Page>
  }
  if (error) {
    return <Page title="Assign form">{backLink}<p className="text-red-700">{error}</p></Page>
  }
  if (!form) {
    return <Page title="Assign form">{backLink}<p className="text-red-700">This form could not be found.</p></Page>
  }

  // after assigning, show a confirmation
  if (assigned) {
    const mother = mothers.find((m) => m.id === motherId)
    return (
      <Page title="Form assigned">
        <p>
          {form.title} was assigned to {mother?.name}, due {dueDate}.
        </p>
        <div className="flex gap-4">
          {backLink}
          <button type="button" onClick={assignAnother} className="font-semibold text-accent underline">
            Assign to another mother
          </button>
        </div>
      </Page>
    )
  }

  return (
    <Page title={`Assign: ${form.title}`}>
      {backLink}
      
      <form onSubmit={handleAssign} className="space-y-5">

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

      {assignError && <p role="alert" className="text-red-700">{assignError}</p>}

      <button type="submit" disabled={assigning} className="block rounded-lg bg-brand px-4 py-2 text-sm font-semibold text-white hover:bg-accent disabled:opacity-60">
        {assigning ? 'Assigning…' : 'Assign form'}
      </button>
      </form>
    </Page>
  )
}