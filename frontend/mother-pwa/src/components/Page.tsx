import { useLayoutEffect, type ReactNode } from 'react'
import { Link, useLocation } from 'react-router-dom'

// Scrolls to the top and moves focus to the content whenever the route changes
export function ScrollToTop() {
  const { pathname } = useLocation()
  useLayoutEffect(() => {
    window.scrollTo(0, 0)
    document.getElementById('main-content')?.focus({ preventScroll: true })
  }, [pathname])
  return null
}

export function Page({ title, back, children }: { title?: string; back?: string; children: ReactNode }) {
  return (
    <main
      id="main-content"
      tabIndex={-1}
      className="flex min-w-0 flex-1 flex-col gap-4 px-4 pb-6 pt-[max(28px,env(safe-area-inset-top))] sm:px-5"
    >
      {back && (
        <Link to={back} className="inline-flex min-h-11 items-center self-start font-semibold text-[var(--ink)]">
          ← Back
        </Link>
      )}
      {title && <h1 className="text-2xl font-semibold leading-tight text-[var(--ink)]">{title}</h1>}
      {children}
    </main>
  )
}

export function ActionLink({ to, children }: { to: string; children: ReactNode }) {
  return (
    <Link
      to={to}
      className="inline-flex min-h-11 items-center justify-center rounded-full border border-[var(--ink)] px-4 py-2 text-sm font-semibold text-[var(--ink)]"
    >
      {children}
    </Link>
  )
}