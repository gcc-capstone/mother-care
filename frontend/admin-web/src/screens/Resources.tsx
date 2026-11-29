import { useEffect, useState } from 'react'
import { Page } from '../components/Page'
import { getResources } from '../api/resources'
import type { Resource } from '../types'

export default function Resources() {
  // if its null, then its still loading. if its array, then it has arrived.
  const [resources, setResources] = useState<Resource[] | null>(null)
  const [error, setError] = useState<string | null>(null)

  // Loads the resources once when the page first appears
  // getResources() returns mock data for now (from api/resources.ts)
  useEffect(() => {
    getResources()
      .then(setResources)
      .catch((e: Error) => setError(e.message))
  }, [])

  return (
    <Page title="Resources">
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