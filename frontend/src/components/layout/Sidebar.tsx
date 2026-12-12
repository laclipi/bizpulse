import { NavLink } from 'react-router-dom'
import {
  LayoutDashboard,
  Users,
  UsersRound,
  ShoppingCart,
  Receipt,
  Settings,
  ChevronRight,
  ChartNoAxesCombined,
} from 'lucide-react'

const navigation = [
  { label: 'Dashboard', path: '/', icon: LayoutDashboard },
  { label: 'Customers', path: '/customers', icon: Users },
  { label: 'Sales', path: '/sales', icon: ShoppingCart },
  { label: 'Expenses', path: '/expenses', icon: Receipt },
  { label: 'Reports', path: '/reports', icon: ChartNoAxesCombined },
  { label: 'Team', path: '/team', icon: UsersRound },
]

function Sidebar() {
  return (
    <aside className="flex h-screen w-16 shrink-0 flex-col bg-ink text-white md:w-64">
      {/* Brand */}
      <div className="flex h-20 items-center justify-center border-b border-white/10 px-2 md:justify-start md:px-6">
        <span className="hidden text-2xl font-bold tracking-tight md:inline">
          BizPulse<span className="text-teal">.</span>
        </span>
        <span className="text-xl font-bold text-teal md:hidden">B.</span>
      </div>

      {/* Navigation label */}
      <div className="hidden px-6 pb-4 pt-8 md:block">
        <p className="text-[10px] font-bold uppercase tracking-[0.2em] text-white/35">
          Main workspace
        </p>
      </div>

      {/* Main navigation */}
      <nav className="flex-1 space-y-1 px-2 pt-6 md:px-3 md:pt-0">
        {navigation.map(({ label, path, icon: Icon }) => (
          <NavLink
            key={path}
            to={path}
            end={path === '/'}
            title={label}
            aria-label={label}
            className={({ isActive }) =>
              `group flex items-center justify-center rounded-xl px-2 py-3 text-sm transition-all md:justify-between md:px-3 ${
                isActive
                  ? 'bg-teal text-white shadow-lg shadow-black/10'
                  : 'text-white/60 hover:bg-white/5 hover:text-white'
              }`
            }
          >
            {({ isActive }) => (
              <>
                <span className="flex items-center gap-3">
                  <Icon size={19} strokeWidth={1.8} />
                  <span className="hidden md:inline">{label}</span>
                </span>

                {isActive && <ChevronRight className="hidden md:block" size={16} />}
              </>
            )}
          </NavLink>
        ))}
      </nav>

      {/* Settings */}
      <div className="border-t border-white/10 p-2 md:p-3">
        <NavLink
          to="/settings"
          title="Settings"
          aria-label="Settings"
          className="flex items-center justify-center gap-3 rounded-xl px-2 py-3 text-sm text-white/55 transition-colors hover:bg-white/5 hover:text-white md:justify-start md:px-3"
        >
          <Settings size={19} />
          <span className="hidden md:inline">Settings</span>
        </NavLink>
      </div>

      {/* Workspace information */}
      <div className="m-3 hidden rounded-xl border border-white/10 bg-white/5 p-4 md:block">
        <p className="text-xs font-semibold text-white/80">BizPulse Workspace</p>
        <p className="mt-1 text-[11px] text-white/40">Your business, under control.</p>
      </div>
    </aside>
  )
}

export default Sidebar
