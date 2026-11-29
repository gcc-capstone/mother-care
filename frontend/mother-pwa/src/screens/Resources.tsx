import { useEffect, useState } from 'react'
import { Page } from '../components/Page'
import { getResources } from '../api/resources'
import type { Resource } from '../types'

/** Mother Resources page: lists resources a mother can use */
export default function Resources() {
  // null = still loading; an array = data has arrived
  const [resources, setResources] = useState<Resource[] | null>(null)
  const [error, setError] = useState<string | null>(null)

  // Load once when the page appears (mock data until the backend exists)
  useEffect(() => {
    getResources()
      .then(setResources)
      .catch((e: Error) => setError(e.message))
  }, [])

  return (
    <Page title="Resources">
      {/* Error and loading states */}
      {error && <p className="text-[var(--alert)]">Could not load resources. Please try again.</p>}
      {!resources && !error && <p className="text-[var(--muted)]">Loading…</p>}

      {/* One card per resource */}
      <ul className="flex flex-col gap-3">
        {resources?.map((r) => (
          <li key={r.id} className="rounded-2xl border border-[var(--border)] bg-white p-4">
            <p className="font-semibold text-[var(--ink)]">{r.name}</p>
            <p className="text-sm text-[var(--muted)]">{r.organization}</p>
            <p className="mt-1 text-sm">{r.description}</p>
          </li>
        ))}
      </ul>
    </Page>
  )
}