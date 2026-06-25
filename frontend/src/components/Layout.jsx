import { NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { IconGrid, IconList, IconPlus, IconLogout } from './Icons'

const NAV_ITEMS = [
  { to: '/dashboard', label: 'Dashboard', icon: IconGrid },
  { to: '/expenses', label: 'Expenses', icon: IconList },
  { to: '/expenses/new', label: 'Add Expense', icon: IconPlus },
]

function initialsOf(name) {
  if (!name) return '?'
  const parts = name.trim().split(/\s+/)
  return parts
    .slice(0, 2)
    .map((p) => p[0]?.toUpperCase())
    .join('')
}

export default function Layout({ eyebrow, title, children }) {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  function handleLogout() {
    logout()
    navigate('/login', { replace: true })
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          Ledger<span className="dot">.</span>
        </div>
        <nav>
          {NAV_ITEMS.map(({ to, label, icon: Icon }) => (
            <NavLink key={to} to={to} end={to === '/expenses'} className={({ isActive }) => (isActive ? 'active' : '')}>
              <Icon />
              <span>{label}</span>
            </NavLink>
          ))}
        </nav>
        <div className="sidebar-footer">
          <div className="user-chip">
            <div className="user-avatar">{initialsOf(user?.fullName)}</div>
            <div className="user-meta">
              <div className="user-name">{user?.fullName}</div>
              <div className="user-email">{user?.email}</div>
            </div>
          </div>
          <button className="logout-btn" onClick={handleLogout}>
            <IconLogout />
            Log out
          </button>
        </div>
      </aside>

      <div className="main-area">
        {(eyebrow || title) && (
          <div className="topbar">
            {eyebrow && <div className="eyebrow">{eyebrow}</div>}
            {title && <h1>{title}</h1>}
          </div>
        )}
        <div className="page-content">{children}</div>
      </div>
    </div>
  )
}
