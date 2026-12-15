import { useEffect, useState } from 'react'
import { getMyGoals, type AssignedGoal } from '../api/goals'
import { Page } from '../components/Page'

export default function Goals() {
  const [goals, setGoals] = useState<AssignedGoal[] | 'error' | null>(null)

  useEffect(() => {
    let active = true
    getMyGoals()
      .then((result) => { if (active) setGoals(result) })
      .catch(() => { if (active) setGoals('error') })
    return () => { active = false }
  }, [])

  return (
    <Page title="Goals">
      {goals === null && <p>Loading goals…</p>}
      {goals === 'error' && <p role="alert">Could not load your goals.</p>}
      {Array.isArray(goals) && goals.length === 0 && <p>No goals assigned yet.</p>}
      {Array.isArray(goals) && goals.length > 0 && (
        <ul className="flex flex-col gap-3">
          {goals.map((goal) => (
            <li key={goal.id} className="rounded-2xl border border-[var(--border)] bg-white p-4">
              <h2 className="font-semibold text-[var(--ink)]">{goal.title}</h2>
              <p className="mt-1 text-sm">{goal.description}</p>
              <p className="mt-2 text-sm text-[var(--muted)]">
                Due <time dateTime={goal.dueDate}>{goal.dueDate}</time>
              </p>
            </li>
          ))}
        </ul>
      )}
    </Page>
  )
}
