import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth, homeFor } from '../context/AuthContext'
import { useToast } from '../context/ToastContext'
import { getErrorMessage } from '../api/client'
import Icon from '../components/Icons'

const DEMO = [
  { label: 'Admin', email: 'admin@studentmanagement.com', password: 'admin123', icon: 'award' },
  { label: 'Faculty', email: 'faculty@studentmanagement.com', password: 'faculty123', icon: 'faculty' },
  { label: 'Student', email: 'student@studentmanagement.com', password: 'student123', icon: 'students' },
]

export default function Login() {
  const { login } = useAuth()
  const toast = useToast()
  const navigate = useNavigate()
  const [form, setForm] = useState({ email: '', password: '' })
  const [busy, setBusy] = useState(false)

  const submit = async (e) => {
    e.preventDefault()
    if (!form.email || !form.password) {
      toast.error('Please enter your email and password')
      return
    }
    setBusy(true)
    try {
      const user = await login(form.email.trim(), form.password)
      toast.success(`Welcome back, ${user.name || user.email}!`)
      navigate(homeFor(user), { replace: true })
    } catch (err) {
      toast.error(getErrorMessage(err, 'Login failed'))
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="auth-page">
      <div className="auth-form-side">
        <div className="auth-logo">
          <span className="brand-badge"><Icon name="graduation" size={19} /></span>
          SMS Portal
        </div>
        <h1 className="auth-card-title">Sign in</h1>
        <p className="auth-card-sub">Access your student management dashboard</p>

        <form onSubmit={submit}>
          <div className="form-field mb-2">
            <label>Email address</label>
            <input
              className="input"
              type="email"
              placeholder="you@school.edu"
              value={form.email}
              onChange={(e) => setForm({ ...form, email: e.target.value })}
              autoFocus
            />
          </div>
          <div className="form-field">
            <label>Password</label>
            <input
              className="input"
              type="password"
              placeholder="••••••••"
              value={form.password}
              onChange={(e) => setForm({ ...form, password: e.target.value })}
            />
          </div>
          <button className="btn btn-primary mt-3" style={{ width: '100%', padding: '11px' }} disabled={busy}>
            {busy ? 'Signing in…' : 'Sign in'}
          </button>
        </form>

        <div className="demo-creds">
          <div className="demo-creds-label">Quick demo access</div>
          <div className="demo-btns">
            {DEMO.map((d) => (
              <button
                key={d.label}
                type="button"
                className="btn btn-secondary btn-sm"
                onClick={() => setForm({ email: d.email, password: d.password })}
              >
                <Icon name={d.icon} size={14} /> {d.label}
              </button>
            ))}
          </div>
        </div>

        <div className="auth-alt-link">
          New student? <Link to="/register">Create an account</Link>
        </div>
      </div>

      <div className="auth-hero">
        <h2>Everything your institution needs,<br />in one place.</h2>
        <p>Manage students, faculty, courses, attendance and grades with a single secure platform built on Spring Boot &amp; React.</p>
        <ul className="hero-points">
          <li><span className="hero-point-icon"><Icon name="students" size={15} /></span> Student &amp; faculty profiles with search and filters</li>
          <li><span className="hero-point-icon"><Icon name="attendance" size={15} /></span> Attendance tracking with monthly reports</li>
          <li><span className="hero-point-icon"><Icon name="marks" size={15} /></span> Automated grading and GPA calculation</li>
          <li><span className="hero-point-icon"><Icon name="dashboard" size={15} /></span> Role-based dashboards for every user</li>
        </ul>
      </div>
    </div>
  )
}
