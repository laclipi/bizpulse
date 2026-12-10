import { Bell, Search, ChevronDown } from 'lucide-react'
import { useLocation } from 'react-router-dom'

const pageTitles: Record<string, string> = {
  '/': 'Dashboard',
  '/customers': 'Customers',
  '/sales': 'Sales',
  '/expenses': 'Expenses',
  '/settings': 'Settings',
}

function Header() {
  const { pathname } = useLocation()
  const title = pageTitles[pathname] ?? 'BizPulse'

  return (
    <header className="flex h-16 shrink-0 items-center justify-between border-b border-ink/10 bg-white px-4 sm:h-20 sm:px-8">
      <div className="min-w-0">
        <h1 className="truncate text-lg font-semibold text-ink sm:text-xl">{title}</h1>
        <p className="hidden text-xs text-ink/45 sm:mt-0.5 sm:block">
          Your business, under control.
        </p>
      </div>

      <div className="flex shrink-0 items-center gap-3 sm:gap-5">
        <button
          type="button"
          aria-label="Search"
          className="text-ink/50 transition-colors hover:text-teal"
        >
          <Search size={19} />
        </button>

        <button
          type="button"
          aria-label="Notifications"
          className="relative text-ink/50 transition-colors hover:text-teal"
        >
          <Bell size={19} />
          <span className="absolute -right-0.5 -top-0.5 h-2 w-2 rounded-full bg-coral ring-2 ring-white" />
        </button>

        <div className="h-8 w-px bg-ink/10" />

        <button
          type="button"
          aria-label="My account"
          className="flex items-center gap-2 text-sm text-ink"
        >
          <span className="flex h-9 w-9 items-center justify-center rounded-full bg-teal/10 text-sm font-semibold text-teal">
            BP
          </span>
          <span className="hidden font-medium sm:block">My account</span>
          <ChevronDown size={16} className="hidden text-ink/40 sm:block" />
        </button>
      </div>
    </header>
  )
}

export default Header
