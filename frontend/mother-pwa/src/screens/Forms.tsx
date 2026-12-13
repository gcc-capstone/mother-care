import { useEffect, useState } from 'react'
import { Page } from '../components/Page'
import { getMyForms } from '../api/forms'
import type { AssignedForm } from '../types'
import { ActionLink } from '../components/Page'

export default function Forms() {
  //State for the list of assigned forms, loading state, and error state
  const [forms, setForms] = useState<AssignedForm[]>([])
  const [loading, setLoading] = useState(true) 
  const [error, setError] = useState('') // '' means no error, anything else is error

  // loads the lsit of assigned forms
  useEffect(() => {
    getMyForms()
      .then((data) => setForms(data))
      .catch(() => setError('Error loading forms'))
      .finally(() => setLoading(false))
  }, [])

  return (
    <Page title="Forms">
      {/* Error and loading states */}
      {error && <p className="text-[var(--alert)]">Could not load forms.</p>}
      {loading && <p className="text-[var(--muted)]">Loading…</p>}

      {/* no assigned forms */}
      {!loading && !error && forms.length === 0 && (
        <p className="text-[var(--muted)]">You have no assigned forms right now.</p>
      )}

      {/* Card per form */}
      <ul className="flex flex-col gap-3">
        {forms?.map((a) => (
          <li key={a.assignmentId} className="rounded-2xl border border-[var(--border)] bg-white p-4">
            <p className="font-semibold text-[var(--ink)]">{a.form.title}</p> 
            <p className="mt-1 text-sm">{a.form.description}</p>
            <p className="mt-2 text-[13px] text-[var(--muted)]">
              {a.status === 'Completed' ? 'Submitted' : `Due ${a.dueDate}`}
            </p>
            <div className="mt-3">
                <ActionLink to={`/forms/${a.assignmentId}`}>Open form</ActionLink>
            </div>
          </li>
        ))}
      </ul>
    </Page>
  )
}