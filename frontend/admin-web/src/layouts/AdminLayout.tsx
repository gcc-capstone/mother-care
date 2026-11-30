import { useEffect, useRef } from 'react'
import { Outlet, useLocation } from 'react-router-dom'
import SideNav from '../components/SideNav'

export default function AdminLayout() {
  const { pathname } = useLocation()
  const mainRef = useRef<HTMLElement>(null)

  // On each page change: jump to the top and move keyboard focus to the content
  useEffect(() => {
    mainRef.current?.focus()
    window.scrollTo(0, 0)
  }, [pathname])

  return (
    <div className="flex min-h-dvh flex-col md:flex-row">
      <a href="#main-content" className="sr-only z-50 rounded bg-white p-3 focus:not-sr-only focus:fixed">
        Skip to content
      </a>
      <SideNav />
      <div className="min-w-0 flex-1">
        <header className="flex min-h-16 items-center justify-between gap-3 border-b border-line bg-white px-4 py-3 lg:px-8">
          <p className="text-sm text-muted">Mother Care · Staff workspace</p>
          {/* TODO: show the signed-in user once login is hooked up */}
        </header>
        <main id="main-content" ref={mainRef} tabIndex={-1} className="outline-none">
          <Outlet />
        </main>
      </div>
    </div>
  )
}