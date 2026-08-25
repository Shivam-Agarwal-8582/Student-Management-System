import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom'
import { useState } from 'react'
import { useAuth } from '../context/AuthContext'
import Icon from './Icons'

const NAV = {
  ROLE_ADMIN: [
    { to: '/admin', end: true, label: 'Dashboard', icon: 'dashboard' },
    { to: '/admin/students', label: 'Students', icon: 'students' },
    { to: '/admin/faculty', label: 'Faculty', icon: 'faculty' },
    { to: '/admin/courses', label: 'Courses', icon: 'courses' },
    { to: '/admin/attendance', label: 'Attendance', icon: 'attendance' },
    { to: '/admin/marks', label: 'Marks', icon: 'marks' },
  ],
  ROLE_FACULTY: [
    { to: '/faculty', end: true, label: 'Dashboard', icon: 'dashboard' },
    { to: '/faculty/courses', label: 'My Courses', icon: 'courses' },
    { to: '/faculty/attendance', label: 'Attendance', icon: 'attendance' },
    { to: '/faculty/marks', label: 'Marks', icon: 'marks' },
    { to: '/faculty/students', label: 'Students', icon: 'students' },
  ],
  ROLE_STUDENT: [
    { to: '/student', end: true, label: 'Dashboard', icon: 'dashboard' },
    { to: '/student/courses', label: 'My Courses', icon: 'bookOpen' },
    { to: '/student/results', label: 'Results', icon: 'marks' },
  ],
}

const roleLabel = (role) => role?.replace('ROLE_', '').toLowerCase()

export default function Layout() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [sidebarOpen, setSidebarOpen] = useState(false)

  const nav = NAV[user?.role] || []

  const handleLogout = async () => {
    await logout()
    navigate('/login')
  }

  const initials = (user?.name || user?.email || '?')
    .split(/[\s@.]+/)
    .filter(Boolean)
    .slice(0, 2)
    .map((s) => s[0].toUpperCase())
    .join('')

  return (
    <div className="app-shell">
      {sidebarOpen && <div className="overlay-sidebar show" onClick={() => setSidebarOpen(false)} />}
      <aside className={`sidebar ${sidebarOpen ? 'open' : ''}`}>
        <div className="sidebar-brand">
          <span className="brand-badge"><Icon name="graduation" size={19} /></span>
          SMS Portal
        </div>
        <nav className="sidebar-nav">
          <div className="nav-section-label">Menu</div>
          {nav.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.end}
              className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}
              onClick={() => setSidebarOpen(false)}
            >
              <Icon name={item.icon} size={17} />
              {item.label}
            </NavLink>
          ))}
        </nav>
        <div className="sidebar-footer">
          <div className="sidebar-user">
            <span className="avatar">{initials}</span>
            <div className="sidebar-user-meta">
              <div className="sidebar-user-name">{user?.name || user?.email}</div>
              <div className="sidebar-user-role">{roleLabel(user?.role)}</div>
            </div>
          </div>
          <button className="btn-logout" onClick={handleLogout}>
            <Icon name="logout" size={15} /> Sign out
          </button>
        </div>
      </aside>

      <div className="main-area">
        <header className="topbar">
          <button className="hamburger" onClick={() => setSidebarOpen(true)}>
            <Icon name="menu" size={22} />
          </button>
          <div className="page-title">
            {nav.find((n) => (n.end ? location.pathname === n.to : location.pathname.startsWith(n.to)))
              ?.label || 'SMS'}
          </div>
          <div className="topbar-user">
            <span className="avatar">{initials}</span>
            <span className="topbar-user-name">{user?.name || user?.email}</span>
          </div>
        </header>
        <main className="content">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
