import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import client, { getErrorMessage } from '../api/client'
import { useToast } from '../context/ToastContext'
import Icon from '../components/Icons'

const empty = {
  name: '', email: '', password: '', phone: '',
  rollNumber: '', dob: '', gender: 'MALE',
  semester: 1, departmentId: '', address: '',
}

export default function Register() {
  const toast = useToast()
  const navigate = useNavigate()
  const [form, setForm] = useState(empty)
  const [departments, setDepartments] = useState([])
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    client.get('/departments').then((res) => setDepartments(res.data.data)).catch(() => {})
  }, [])

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value })

  const submit = async (e) => {
    e.preventDefault()
    setBusy(true)
    try {
      await client.post('/auth/register', {
        role: 'STUDENT',
        name: form.name,
        email: form.email,
        password: form.password,
        phone: form.phone,
        rollNumber: form.rollNumber,
        dob: form.dob || null,
        gender: form.gender,
        semester: Number(form.semester),
        departmentId: form.departmentId ? Number(form.departmentId) : null,
        address: form.address,
      })
      toast.success('Account created! You can sign in now.')
      navigate('/login')
    } catch (err) {
      toast.error(getErrorMessage(err, 'Registration failed'))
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
        <h1 className="auth-card-title">Student registration</h1>
        <p className="auth-card-sub">Create your account to access courses, attendance and results</p>

        <form onSubmit={submit}>
          <div className="form-grid">
            <div className="form-field full">
              <label>Full name <span className="req">*</span></label>
              <input className="input" required value={form.name} onChange={set('name')} placeholder="Jane Doe" />
            </div>
            <div className="form-field">
              <label>Email <span className="req">*</span></label>
              <input className="input" type="email" required value={form.email} onChange={set('email')} placeholder="jane@school.edu" />
            </div>
            <div className="form-field">
              <label>Password <span className="req">*</span></label>
              <input className="input" type="password" required minLength={6} value={form.password} onChange={set('password')} placeholder="Min. 6 characters" />
            </div>
            <div className="form-field">
              <label>Roll number <span className="req">*</span></label>
              <input className="input" required value={form.rollNumber} onChange={set('rollNumber')} placeholder="CS-2026-014" />
            </div>
            <div className="form-field">
              <label>Phone <span className="req">*</span></label>
              <input className="input" required value={form.phone} onChange={set('phone')} placeholder="+911234567890" />
            </div>
            <div className="form-field">
              <label>Date of birth <span className="req">*</span></label>
              <input className="input" type="date" required value={form.dob} onChange={set('dob')} />
            </div>
            <div className="form-field">
              <label>Gender</label>
              <select className="input" value={form.gender} onChange={set('gender')}>
                <option>MALE</option>
                <option>FEMALE</option>
                <option>OTHER</option>
              </select>
            </div>
            <div className="form-field">
              <label>Department <span className="req">*</span></label>
              <select className="input" required value={form.departmentId} onChange={set('departmentId')}>
                <option value="">Select department…</option>
                {departments.map((d) => (
                  <option key={d.id} value={d.id}>{d.code} — {d.name}</option>
                ))}
              </select>
            </div>
            <div className="form-field">
              <label>Semester</label>
              <select className="input" value={form.semester} onChange={(e) => setForm({ ...form, semester: e.target.value })}>
                {[1, 2, 3, 4, 5, 6, 7, 8].map((s) => <option key={s} value={s}>{s}</option>)}
              </select>
            </div>
            <div className="form-field full">
              <label>Address</label>
              <textarea className="input" value={form.address} onChange={set('address')} placeholder="Street, city…" />
            </div>
          </div>

          <button className="btn btn-primary mt-3" style={{ width: '100%', padding: '11px' }} disabled={busy}>
            {busy ? 'Creating account…' : 'Create account'}
          </button>
        </form>

        <div className="auth-alt-link">
          Already registered? <Link to="/login">Sign in</Link>
        </div>
      </div>

      <div className="auth-hero">
        <h2>Join your campus<br />in under a minute.</h2>
        <p>Once registered you can view enrolled courses, track attendance percentage and check semester results the moment faculty publish them.</p>
      </div>
    </div>
  )
}
