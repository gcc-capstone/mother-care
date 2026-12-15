import { useEffect, useState, type SubmitEvent } from 'react'
import { assignPremadeGoal, getGoalAssignmentOptions, type GoalAssignmentOptions } from '../api/goalAssignments'
import { Page } from '../components/Page'

export default function Goals() {
  const [options, setOptions] = useState<GoalAssignmentOptions | 'error' | null>(null)

  const [parentId, setParentId] = useState('')
  const [templateId, setTemplateId] = useState('')
  const [dueDate, setDueDate] = useState('')
  const [submitState, setSubmitState] = useState<'idle' | 'pending' | 'success' | 'error'>('idle')

  useEffect(() => {
    let active = true
    getGoalAssignmentOptions()
      .then((result) => { if (active) setOptions(result) })
      .catch(() => { if (active) setOptions('error') })
    return () => { active = false }
  }, [])

  async function handleAssign(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!parentId || !templateId || !dueDate || submitState === 'pending') return
    setSubmitState('pending')
    try {
      await assignPremadeGoal(parentId, Number(templateId), dueDate)
      setSubmitState('success')
      setTemplateId('')
      setDueDate('')
    } catch {
      setSubmitState('error')
    }
  }

  return (
    <Page title="Goals">
      {options === null && <p>Loading assignment options…</p>}
      {options === 'error' && <p role="alert">Could not load assignment options.</p>}
      {options && options !== 'error' && options.templates.length === 0 && <p>No premade goals available.</p>}
      {options && options !== 'error' && (
        <form onSubmit={handleAssign} onChange={() => setSubmitState('idle')}>
          <fieldset className="space-y-3" disabled={submitState === 'pending'}>
            <legend className="mb-2 text-lg font-semibold">Assign a premade goal</legend>
            <label className="block">Parent
              <select className="mt-1 block w-full rounded border border-line p-2" value={parentId}
                onChange={(event) => setParentId(event.target.value)} required disabled={!options.parents.length}>
                <option value="" disabled>Select a parent</option>
                {options.parents.map((parent) => <option key={parent.id} value={parent.id}>{parent.name}</option>)}
              </select>
            </label>
            <label className="block">Premade goal
              <select className="mt-1 block w-full rounded border border-line p-2" value={templateId}
                onChange={(event) => setTemplateId(event.target.value)} required disabled={!options.templates.length}>
                <option value="" disabled>Select a goal</option>
                {options.templates.map((template) => <option key={template.id} value={template.id}>{template.name}</option>)}
              </select>
            </label>
            <label className="block">Due date
              <input className="mt-1 block w-full rounded border border-line p-2" type="date"
                value={dueDate} onChange={(event) => setDueDate(event.target.value)} required />
            </label>
            <button type="submit" className="rounded bg-ink px-4 py-2 text-white disabled:opacity-50"
              disabled={!parentId || !templateId || !dueDate}>
              {submitState === 'pending' ? 'Assigning…' : 'Assign'}
            </button>
          </fieldset>
          {submitState === 'success' && <p role="status">Goal assigned.</p>}
          {submitState === 'error' && <p role="alert">Could not assign the goal. Please try again.</p>}
        </form>
      )}
    </Page>
  )
}
