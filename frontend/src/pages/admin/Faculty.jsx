import { useCallback, useEffect, useRef, useState } from 'react'
import client, { getErrorMessage } from '../../api/client'
import { useToast } from '../../context/ToastContext'
import Modal from '../../components/Modal'
import ConfirmDialog from '../../components/ConfirmDialog'
import Icon from '../../components/Icons'
import { Spinner, EmptyState, Pagination, initialsOf, fmtDate } from '../../components/ui'

const blankForm = { name: '', email: '', phone: '', qualification: '', departmentId: '', password: '' }

export default function Faculty() {
  const toast = useToast()
  const [data, setData] = useState(null)
  const [departments, setDepartments] = useState([])
  const [filters, setFilters] = useState({ search: '', departmentId: '' })
  const [page, setPage] = useState(0)
  const [loading, setLoading] = useState(true)
  const debounceRef = useRef()

  const [formOpen, setFormOpen] = useState(false)
  const [editing, setEditing] = useState(null)
  const [form, setForm] = useState(blankForm)
  const [saving, setSaving] = useState(false)

  const [deleteTarget, setDeleteTarget] = useState(null)
  const [deleting, setDeleting] = useState(false)

  useEffect(() => {
    client.get('/departments').then((res) => setDepartments(res.data.data)).catch(() => {})
  }, [])

  const fetchFaculty = useCallback(async (opts = {}) => {
    setLoading(true)
    try {
      const params = { page: opts.page ?? page, size: 8, sortBy: 'id', sortDir: 'asc' }
      const f = opts.filters ?? filters
      if (f.search) params.search = f.search
      if (f.departmentId) params.departmentId = f.departmentId
      const res = await client.get('/faculty', { params })
      setData(res.data.data)
    } catch (err) {
      toast.error(getErrorMessage(err))
    } finally {
      setLoading(false)
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [page, filters])

  useEffect(() => { fetchFaculty() }, [fetchFaculty])

  const onSearch = (value) => {
    clearTimeout(debounceRef.current)
    debounceRef.current = setTimeout(() => {
      setPage(0)
      fetchFaculty({ filters: { ...filters, search: value }, page: 0 })
    }, 400)
    setFilters({ ...filters, search: value })
  }

  const onDeptFilter = (e) => {
    const next = { ...filters, departmentId: e.target.value }
    setFilters(next)
    setPage(0)
    fetchFaculty({ filters: next, page: 0 })
  }

  const openCreate = () => { setEditing(null); setForm(blankForm); setFormOpen(true) }

  const openEdit = (f) => {
    const dept = departments.find((d) => d.code === f.departmentCode)
    setEditing(f)
    setForm({
      name: f.name || '',
      email: f.email || '',
      phone: f.phone || '',
      qualification: f.qualification || '',
      departmentId: dept ? String(dept.id) : '',
      password: '',
    })
    setFormOpen(true)
  }

  const save = async (e) => {
    e.preventDefault()
    setSaving(true)
    const payload = { ...form, departmentId: Number(form.departmentId), password: form.password || undefined }
    try {
      if (editing) {
        await client.put(`/faculty/${editing.id}`, payload)
        toast.success('Faculty updated')
      } else {
        await client.post('/faculty', payload)
        toast.success('Faculty created — default password is faculty@123')
      }
      setFormOpen(false)
      fetchFaculty()
    } catch (err) {
      toast.error(getErrorMessage(err))
    } finally {
      setSaving(false)
    }
  }

  const confirmDelete = async () => {
    setDeleting(true)
    try {
      await client.delete(`/faculty/${deleteTarget.id}`)
      toast.success(`${deleteTarget.name} deleted`)
      setDeleteTarget(null)
      fetchFaculty()
    } catch (err) {
      toast.error(getErrorMessage(err))
    } finally {
      setDeleting(false)
    }
  }

  return (
    <>
      <div className="page-header">
        <div>
          <h1>Faculty</h1>
          <p className="page-subtitle">Manage teaching staff and their departments</p>
        </div>
        <button className="btn btn-primary" onClick={openCreate}>
          <Icon name="plus" size={15} /> Add faculty
        </button>
      </div>

      <div className="card">
        <div className="filter-bar">
          <div style={{ position: 'relative', flex: 1, minWidth: 220 }}>
            <span style={{ position: 'absolute', left: 11, top: 9, color: '#94a3b8' }}>
              <Icon name="search" size={15} />
            </span>
            <input
              className="input search-input"
              placeholder="Search name, email or qualification…"
              value={filters.search}
              onChange={(e) => onSearch(e.target.value)}
              style={{ paddingLeft: 34 }}
            />
          </div>
          <select className="input" value={filters.departmentId} onChange={onDeptFilter}>
            <option value="">All departments</option>
            {departments.map((d) => <option key={d.id} value={d.id}>{d.code}</option>)}
          </select>
        </div>

        {loading ? (
          <Spinner />
        ) : !data?.content?.length ? (
          <EmptyState icon="faculty" title="No faculty found" subtitle="Try adjusting your search or filters." />
        ) : (
          <>
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Faculty</th>
                    <th>Qualification</th>
                    <th>Department</th>
                    <th>Joined</th>
                    <th style={{ textAlign: 'right' }}>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {data.content.map((f) => (
                    <tr key={f.id}>
                      <td>
                        <div className="cell-user">
                          <span className="avatar" style={{ width: 36, height: 36, fontSize: 13 }}>{initialsOf(f.name)}</span>
                          <div>
                            <div className="cell-main">{f.name}</div>
                            <div className="cell-sub">{f.email} · {f.phone}</div>
                          </div>
                        </div>
                      </td>
                      <td>{f.qualification}</td>
                      <td><span className="badge badge-purple">{f.departmentCode}</span></td>
                      <td className="muted">{fmtDate(f.createdDate)}</td>
                      <td>
                        <div className="row-actions">
                          <button className="btn-icon" title="Edit" onClick={() => openEdit(f)}>
                            <Icon name="edit" size={15} />
                          </button>
                          <button className="btn-icon danger" title="Delete" onClick={() => setDeleteTarget(f)}>
                            <Icon name="trash" size={15} />
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <div className="table-footer">
              <span className="table-count">
                {data.totalElements} member{data.totalElements !== 1 && 's'} · page {data.number + 1} of {data.totalPages || 1}
              </span>
              <Pagination page={data.number} totalPages={data.totalPages} onChange={(p) => setPage(p)} />
            </div>
          </>
        )}
      </div>

      {formOpen && (
        <Modal
          title={editing ? `Edit ${editing.name}` : 'Add new faculty'}
          onClose={() => setFormOpen(false)}
          footer={
            <>
              <button className="btn btn-secondary" onClick={() => setFormOpen(false)} disabled={saving}>Cancel</button>
              <button className="btn btn-primary" form="faculty-form" disabled={saving}>
                {saving ? 'Saving…' : editing ? 'Save changes' : 'Create faculty'}
              </button>
            </>
          }
        >
          <form id="faculty-form" onSubmit={save}>
            <div className="form-grid">
              <div className="form-field full">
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
                <label>Qualification <span className="req">*</span></label>
                <input className="input" required placeholder="Ph.D. in Physics" value={form.qualification}
                  onChange={(e) => setForm({ ...form, qualification: e.target.value })} />
              </div>
              <div className="form-field">
                <label>Department <span className="req">*</span></label>
                <select className="input" required value={form.departmentId}
                  onChange={(e) => setForm({ ...form, departmentId: e.target.value })}>
                  <option value="">Select…</option>
                  {departments.map((d) => <option key={d.id} value={d.id}>{d.code} — {d.name}</option>)}
                </select>
              </div>
              <div className="form-field full">
                <label>{editing ? 'Reset password (optional)' : 'Password (optional)'}</label>
                <input className="input" type="password" minLength={6}
                  placeholder={editing ? 'Leave blank to keep current' : 'Defaults to faculty@123'}
                  value={form.password}
                  onChange={(e) => setForm({ ...form, password: e.target.value })} />
              </div>
            </div>
          </form>
        </Modal>
      )}

      {deleteTarget && (
        <ConfirmDialog
          title="Delete faculty?"
          message={`This permanently removes ${deleteTarget.name} and their login credentials.`}
          busy={deleting}
          onCancel={() => setDeleteTarget(null)}
          onConfirm={confirmDelete}
        />
      )}
    </>
  )
}
