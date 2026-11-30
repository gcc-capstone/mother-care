import { NavLink } from 'react-router-dom'

const links = [
  { to: '/dashboard', label: 'Dashboard' },
  { to: '/mothers', label: 'Mothers' },
  { to: '/forms', label: 'Forms' },
  { to: '/resources', label: 'Resources' },
  { to: '/goals', label: 'Goals' },
]

export default function SideNav() {
  return (
    <aside className="flex shrink-0 flex-col gap-5 bg-brand p-4 text-white md:sticky md:top-0 md:h-dvh md:w-52 md:overflow-y-auto lg:w-60 lg:p-5">
      <div className="flex items-center gap-3">
        <div className="grid size-11 place-items-center rounded-xl bg-[#dcece6] font-serif text-xl font-bold text-brand">
          mc
        </div>
        <div>
          <p className="font-serif text-xl font-bold">Mother Care</p>
          <p className="text-[10px] tracking-wider text-[#b9cec8]">FAMILY LIFE NETWORK</p>
        </div>
      </div>

      <nav aria-label="Main navigation" className="flex flex-wrap gap-1 md:flex-col">
        {links.map((link) => (
          <NavLink
            key={link.to}
            to={link.to}
            className={({ isActive }) =>
              `flex min-h-11 items-center rounded-lg px-3 text-sm font-semibold transition ${
                isActive ? 'bg-[#2d5b52] text-white' : 'text-[#c7dad5] hover:bg-[#2d5b52]'
              }`
            }
          >
            {link.label}
          </NavLink>
        ))}
      </nav>
    </aside>
  )
}