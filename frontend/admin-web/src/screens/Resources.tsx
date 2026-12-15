import { useEffect, useState, type SubmitEvent } from 'react'
import { Page } from '../components/Page'
import { getResources } from '../api/resources'
import { assignResource, getResourceAssignmentOptions, type ResourceAssignmentOptions } from '../api/resourceAssignments'
import type { Resource } from '../types'

export default function Resources() {
  // if its null, then its still loading. if its array, then it has arrived.
  const [resources, setResources] = useState<Resource[] | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [options, setOptions] = useState<ResourceAssignmentOptions | 'error' | null>(null)
  const [parentId, setParentId] = useState('')
  const [resourceId, setResourceId] = useState('')
  const [submitState, setSubmitState] = useState<'idle' | 'pending' | 'success' | 'error'>('idle')

  // Loads the resources once when the page first appears
  // getResources() returns mock data for now (from api/resources.ts)
  useEffect(() => {
    getResources()
      .then(setResources)
      .catch((e: Error) => setError(e.message))
  }, [])

  useEffect(() => {
    let active = true
    getResourceAssignmentOptions()
      .then((result) => { if (active) setOptions(result) })
      .catch(() => { if (active) setOptions('error') })
    return () => { active = false }
  }, [])

  async function handleAssign(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!parentId || !resourceId || submitState === 'pending') return
    setSubmitState('pending')
    try {
      await assignResource(parentId, Number(resourceId))
      setSubmitState('success')
    } catch {
      setSubmitState('error')
    }
  }

  return (
    <Page title="Resources">
      <form aria-labelledby="assign-resource-heading" onSubmit={handleAssign}>
        <h2 id="assign-resource-heading" className="text-lg font-semibold">Assign a resource</h2>
        {options === null && <p>Loading assignment options…</p>}
        {options === 'error' && <p role="alert">Could not load assignment options.</p>}
        {options && options !== 'error' && (
          <label className="mt-3 block">
            Parent
            <select className="mt-1 block w-full rounded border border-line p-2" value={parentId}
              onChange={(event) => { setParentId(event.target.value); setSubmitState('idle') }}
              disabled={options.parents.length === 0 || submitState === 'pending'} required>
              <option value="" disabled>{options.parents.length ? 'Select a parent' : 'No parents available'}</option>
              {options.parents.map((parent) => (
                <option key={parent.id} value={parent.id}>{parent.name}</option>
              ))}
            </select>
          </label>
        )}
        {options && options !== 'error' && (
          <label className="mt-3 block">
            Resource
            <select className="mt-1 block w-full rounded border border-line p-2" value={resourceId}
              onChange={(event) => { setResourceId(event.target.value); setSubmitState('idle') }}
              disabled={options.resources.length === 0 || submitState === 'pending'} required>
              <option value="" disabled>{options.resources.length ? 'Select a resource' : 'No resources available'}</option>
              {options.resources.map((resource) => (
                <option key={resource.id} value={resource.id}>{resource.name}</option>
              ))}
            </select>
          </label>
        )}
        {options && options !== 'error' && (
          <button type="submit" className="mt-3 rounded bg-ink px-4 py-2 text-white disabled:opacity-50"
            disabled={!parentId || !resourceId || submitState === 'pending'}>
            {submitState === 'pending' ? 'Assigning…' : 'Assign'}
          </button>
        )}
        {submitState === 'success' && <p role="status">Resource assigned.</p>}
        {submitState === 'error' && <p role="alert">Could not assign the resource. Please try again.</p>}
      </form>

      {/* Error and loading states */}
      {error && <p className="text-red-700">Could not load resources: {error}</p>}
      {!resources && !error && <p className="text-muted">Loading…</p>}

      {/* Resource list: one card per resource */}
      <ul className="space-y-3">
        {resources?.map((r) => (
          <li key={r.id} className="rounded-lg border border-line bg-white p-4">
            <p className="font-semibold">{r.name}</p>
            <p className="text-sm text-muted">{r.organization} · {r.category}</p>
            <p className="mt-1 text-sm">{r.description}</p>
          </li>
        ))}
      </ul>
    </Page>
  )
}