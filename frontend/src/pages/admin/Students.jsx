import { useCallback, useEffect, useRef, useState } from 'react'
import client, { getErrorMessage } from '../../api/client'
import { useAuth } from '../../context/AuthContext'
import { useToast } from '../../context/ToastContext'
import Modal from '../../components/Modal'
import ConfirmDialog from '../../components/ConfirmDialog'
import Icon from '../../components/Icons'
import {
  Spinner, EmptyState, StatusBadge, Pagination, initialsOf,
} from '../../components/ui'

const blankForm = {
  rollNumber: '', name: '', email: '', phone: '', dob: '',
  gender: 'MALE', address: '', departmentId: '', semester: 1,
  status: 'ACTIVE', password: '',
}

export default function Students({ readOnly = false }) {
  const { user } = useAuth()
  const toast = useToast()
  const isAdmin = user?.role === 'ROLE_ADMIN'
  const canEdit = isAdmin && !readOnly

  const [data, setData] = useState(null)
  const [departments, setDepartments] = useState([])
  const [filters, setFilters] = useState({ search: '', departmentId: '', semester: '', status: '' })
  const [page, setPage] = useState(0)
  const [loading, setLoading] = useState(true)
  const debounceRef = useRef()

  const [formOpen, setFormOpen] = useState(false)
  const [editing, setEditing] = useState(null)
  const [form, setForm] = useState(blankForm)
  const [saving, setSaving] = useState(false)

  const [deleteTarget, setDeleteTarget] = useState(null)
  const [deleting, setDeleting] = useState(false)

  const fetchStudents = useCallback(async (opts = {}) => {
    setLoading(true)
    try {
      const params = {
        page: opts.page ?? page,
        size: 8,
        sortBy: 'id',
        sortDir: 'asc',
      }
      const f = opts.filters ?? filters
      if (f.search) params.search = f.search
      if (f.departmentId) params.departmentId = f.departmentId
      if (f.semester) params.semester = f.semester
      if (f.status) params.status = f.status
      const res = await client.get('/students', { params })
      setData(res.data.data)
    } catch (err) {
      toast.error(getErrorMessage(err))
    } finally {
      setLoading(false)
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [page, filters])

  useEffect(() => { setDepartmentsLoad() }, [])
  const setDepartmentsLoad = () => {
    client.get('/departments').then((res) => setDepartments(res.data.data)).catch(() => {})
  }

  useEffect(() => { fetchStudents() }, [fetchStudents])

  const onSearch = (value) => {
    clearTimeout(debounceRef.current)
    debounceRef.current = setTimeout(() => {
      setPage(0)
      fetchStudents({ filters: { ...filters, search: value }, page: 0 })
    }, 400)
    setFilters({ ...filters, search: value })
  }

  const onFilterChange = (key) => (e) => {
    const next = { ...filters, [key]: e.target.value }
    setFilters(next)
    setPage(0)
    fetchStudents({ filters: next, page: 0 })
  }

  const openCreate = () => {
    setEditing(null)
    setForm(blankForm)
    setFormOpen(true)
  }

  const openEdit = (s) => {
    const dept = departments.find((d) => d.code === s.departmentCode)
    setEditing(s)
    setForm({
      rollNumber: s.rollNumber || '',
      name: s.name || '',
      email: s.email || '',
      phone: s.phone || '',
      dob: s.dob || '',
      gender: s.gender || 'MALE',
      address: s.address || '',
      departmentId: dept ? String(dept.id) : '',
      semester: s.semester || 1,
      status: s.status || 'ACTIVE',
      password: '',
    })
    setFormOpen(true)
  }

  const save = async (e) => {
    e.preventDefault()
    setSaving(true)
    const payload = {
      ...form,
      departmentId: Number(form.departmentId),
      semester: Number(form.semester),
      dob: form.dob || null,
      password: form.password || undefined,
    }
    try {
      if (editing) {
        await client.put(`/students/${editing.id}`, payload)
        toast.success('Student updated')
      } else {
        await client.post('/students', payload)
        toast.success('Student created')
      }
      setFormOpen(false)
      fetchStudents()
    } catch (err) {
      toast.error(getErrorMessage(err))
    } finally {
      setSaving(false)
    }
  }

  const confirmDelete = async () => {
    setDeleting(true)
    try {
      await client.delete(`/students/${deleteTarget.id}`)
      toast.success(`${deleteTarget.name} deleted`)
      setDeleteTarget(null)
      fetchStudents()
    } catch (err) {
      toast.error(getErrorMessage(err))
    } finally {
      setDeleting(false)
    }
  }

  const uploadPhoto = async (studentId) => {
    const input = document.createElement('input')
    input.type = 'file'
    input.accept = 'image/*'
    input.onchange = async () => {
      const file = input.files?.[0]
      if (!file) return
      const fd = new FormData()
      fd.append('file', file)
      try {
        await client.post(`/students/${studentId}/photo`, fd)
        toast.success('Photo updated')
        fetchStudents()
      } catch (err) {
        toast.error(getErrorMessage(err))
      }
    }
    input.click()
  }

  const exportFile = async (fmt) => {
    try {
      const res = await client.get(`/students/export/${fmt}`, { responseType: 'blob' })
      const url = URL.createObjectURL(res.data)
      const a = document.createElement('a')
      a.href = url
      a.download = fmt === 'excel' ? 'students.xlsx' : `students.${fmt}`
      a.click()
      URL.revokeObjectURL(url)
      toast.success(`Exported ${a.download}`)
    } catch (err) {
      toast.error(getErrorMessage(err))
    }
  }

  return (
    <>
      <div className="page-header">
        <div>
          <h1>Students</h1>
          <p className="page-subtitle">
            {readOnly ? 'Browse student directory' : 'Manage student profiles, enrollment and records'}
          </p>
        </div>
        {canEdit && (
          <div className="page-actions">
            <button className="btn btn-secondary" onClick={() => exportFile('csv')}>
              <Icon name="download" size={15} /> CSV
            </button>
            <button className="btn btn-secondary" onClick={() => exportFile('excel')}>
              <Icon name="download" size={15} /> Excel
            </button>
            <button className="btn btn-primary" onClick={openCreate}>
              <Icon name="plus" size={15} /> Add student
            </button>
          </div>
        )}
      </div>

      <div className="card">
        <div className="filter-bar">
          <div style={{ position: 'relative', flex: 1, minWidth: 220 }}>
            <span style={{ position: 'absolute', left: 11, top: 9, color: '#94a3b8' }}>
              <Icon name="search" size={15} />
            </span>
            <input
              className="input search-input"
              placeholder="Search name, email or roll number…"
              value={filters.search}
              onChange={(e) => onSearch(e.target.value)}
              style={{ paddingLeft: 34 }}
            />
          </div>
          <select className="input" value={filters.departmentId} onChange={onFilterChange('departmentId')}>
            <option value="">All departments</option>
            {departments.map((d) => <option key={d.id} value={d.id}>{d.code}</option>)}
          </select>
          <select className="input" value={filters.semester} onChange={onFilterChange('semester')}>
            <option value="">All semesters</option>
            {[1, 2, 3, 4, 5, 6, 7, 8].map((s) => <option key={s} value={s}>Sem {s}</option>)}
          </select>
          <select className="input" value={filters.status} onChange={onFilterChange('status')}>
            <option value="">Any status</option>
            <option>ACTIVE</option>
            <option>INACTIVE</option>
            <option>GRADUATED</option>
          </select>
        </div>

        {loading ? (
          <Spinner />
        ) : !data?.content?.length ? (
          <EmptyState icon="students" title="No students found" subtitle="Try adjusting your search or filters." />
        ) : (
          <>
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Student</th>
                    <th>Department</th>
                    <th>Semester</th>
                    <th>CGPA</th>
                    <th>Status</th>
                    {canEdit && <th style={{ textAlign: 'right' }}>Actions</th>}
                  </tr>
                </thead>
                <tbody>
                  {data.content.map((s) => (
                    <tr key={s.id}>
                      <td>
                        <div className="cell-user">
                          {s.photo ? (
                            <img className="avatar" src={`/uploads/${s.photo}`} alt="" width="36" height="36" />
                          ) : (
                            <span className="avatar" style={{ width: 36, height: 36, fontSize: 13 }}>{initialsOf(s.name)}</span>
                          )}
                          <div>
                            <div className="cell-main">{s.name}</div>
                            <div className="cell-sub">{s.rollNumber} · {s.email}</div>
                          </div>
                        </div>
                      </td>
                      <td><span className="badge badge-purple">{s.departmentCode}</span></td>
                      <td>{s.semester}</td>
                      <td><strong>{s.cgpa?.toFixed(2)}</strong></td>
                      <td><StatusBadge value={s.status} /></td>
                      {canEdit && (
                        <td>
                          <div className="row-actions">
                            <button className="btn-icon" title="Upload photo" onClick={() => uploadPhoto(s.id)}>
                              <Icon name="camera" size={15} />
                            </button>
                            <button className="btn-icon" title="Edit" onClick={() => openEdit(s)}>
                              <Icon name="edit" size={15} />
                            </button>
                            <button className="btn-icon danger" title="Delete" onClick={() => setDeleteTarget(s)}>
                              <Icon name="trash" size={15} />
                            </button>
                          </div>
                        </td>
                      )}
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <div className="table-footer">
              <span className="table-count">
                {data.totalElements} student{data.totalElements !== 1 && 's'} · page {data.number + 1} of {data.totalPages || 1}
              </span>
              <Pagination page={data.number} totalPages={data.totalPages} onChange={(p) => setPage(p)} />
            </div>
          </>
        )}
      </div>

      {formOpen && (
        <Modal
          title={editing ? `Edit ${editing.name}` : 'Add new student'}
          onClose={() => setFormOpen(false)}
          size="modal-lg"
          footer={
            <>
              <button className="btn btn-secondary" onClick={() => setFormOpen(false)} disabled={saving}>Cancel</button>
              <button className="btn btn-primary" form="student-form" disabled={saving}>
                {saving ? 'Saving…' : editing ? 'Save changes' : 'Create student'}
              </button>
            </>
          }
        >
          <form id="student-form" onSubmit={save}>
            <div className="form-grid">
              <div className="form-field">
                <label>Roll number <span className="req">*</span></label>
                <input className="input" required maxLength={20} value={form.rollNumber}
                  onChange={(e) => setForm({ ...form, rollNumber: e.target.value })} />
              </div>
              <div className="form-field">
                <label>Full name <span className="req">*</span></label>
                <input className="input" required value={form.name}
                  onChange={(e) => setForm({ ...form, name: e.target.value })} />
              </div>
              <div className="form-field">
                <label>Email <span className="req">*</span></label>
                <input className="input" type="email" required value={form.email}
                  onChange={(e) => setForm({ ...form, email: e.target.value })} />
              </div>
              <div className="form-field">
                <label>Phone <span className="req">*</span></label>
                <input className="input" required placeholder="+911234567890" value={form.phone}
                  onChange={(e) => setForm({ ...form, phone: e.target.value })} />
              </div>
              <div className="form-field">
                <label>Date of birth <span className="req">*</span></label>
                <input className="input" type="date" required value={form.dob}
                  onChange={(e) => setForm({ ...form, dob: e.target.value })} />
              </div>
              <div className="form-field">
                <label>Gender <span className="req">*</span></label>
                <select className="input" value={form.gender}
                  onChange={(e) => setForm({ ...form, gender: e.target.value })}>
                  <option>MALE</option>
                  <option>FEMALE</option>
                  <option>OTHER</option>
                </select>
              </div>
              <div className="form-field">
                <label>Department <span className="req">*</span></label>
                <select className="input" required value={form.departmentId}
                  onChange={(e) => setForm({ ...form, departmentId: e.target.value })}>
                  <option value="">Select…</option>
                  {departments.map((d) => <option key={d.id} value={d.id}>{d.code} — {d.name}</option>)}
                </select>
              </div>
              <div className="form-field">
                <label>Semester <span className="req">*</span></label>
                <select className="input" value={form.semester}
                  onChange={(e) => setForm({ ...form, semester: e.target.value })}>
                  {[1, 2, 3, 4, 5, 6, 7, 8].map((s) => <option key={s} value={s}>{s}</option>)}
                </select>
              </div>
              <div className="form-field">
                <label>Status <span className="req">*</span></label>
                <select className="input" value={form.status}
                  onChange={(e) => setForm({ ...form, status: e.target.value })}>
                  <option>ACTIVE</option>
                  <option>INACTIVE</option>
                  <option>GRADUATED</option>
                </select>
              </div>
              <div className="form-field">
                <label>{editing ? 'Reset password (optional)' : 'Password (optional)'}</label>
                <input className="input" type="password" minLength={6}
                  placeholder={editing ? 'Leave blank to keep current' : `Defaults to ${form.rollNumber}@123`}
                  value={form.password}
                  onChange={(e) => setForm({ ...form, password: e.target.value })} />
              </div>
              <div className="form-field full">
                <label>Address</label>
                <textarea className="input" value={form.address}
                  onChange={(e) => setForm({ ...form, address: e.target.value })} />
              </div>
            </div>
          </form>
        </Modal>
      )}

      {deleteTarget && (
        <ConfirmDialog
          title="Delete student?"
          message={`This permanently removes ${deleteTarget.name} (${deleteTarget.rollNumber}) along with their login credentials.`}
          busy={deleting}
          onCancel={() => setDeleteTarget(null)}
          onConfirm={confirmDelete}
        />
      )}
    </>
  )
}
