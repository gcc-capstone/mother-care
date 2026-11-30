import { Outlet } from 'react-router-dom'
import NavBar from '../components/NavBar'
import { ScrollToTop } from '../components/Page'

export default function AppLayout() {
  return (
    <>
      <ScrollToTop />
      <div className="mx-auto flex min-h-dvh max-w-[430px] flex-col bg-[var(--bg)]">
        <a href="#main-content" className="sr-only z-20 bg-white p-3 focus:not-sr-only">
          Skip to content
        </a>
        <Outlet />
        <NavBar />
      </div>
    </>
  )
}