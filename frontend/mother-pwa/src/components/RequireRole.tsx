import { useEffect, useState, type ReactNode } from 'react'
import { getCurrentUser } from '../api/currentUser'
import type { CurrentUser, Role } from '../types'

// Component that checks if the current user has the required role and renders children if they do, or an error message if they don't
export default function RequireRole({ role, children }: { role: Role; children: ReactNode }) {
  // undefined = still checking; null = not signed in
  const [user, setUser] = useState<CurrentUser | null | undefined>(undefined)

  useEffect(() => {
    getCurrentUser()
      .then(setUser)
      .catch(() => setUser(null))
  }, [])

  if (user === undefined) return <p className="p-6 text-muted">Loading…</p>

  // TODO: send to the login page once it exists
  if (user === null) return <p className="p-6">Please sign in.</p>

  if (!user.roles.includes(role)) {
    return (
      <div className="p-6">
        <h1 className="text-2xl font-semibold text-[var(--ink)]">You don't have access</h1>
        <p className="text-[var(--muted)]">This page isn't available on your account.</p>
      </div>
    )
  }

  return children
}