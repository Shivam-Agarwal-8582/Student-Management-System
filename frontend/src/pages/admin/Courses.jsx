import { useCallback, useEffect, useRef, useState } from 'react'
import client, { getErrorMessage } from '../../api/client'
import { useAuth } from '../../context/AuthContext'
import { useToast } from '../../context/ToastContext'
import Modal from '../../components/Modal'
import ConfirmDialog from '../../components/ConfirmDialog'
import Icon from '../../components/Icons'
import { Spinner, EmptyState, Pagination } from '../../components/ui'

const blankForm = { courseCode: '', courseName: '', credits: 3, semester: 1, facultyId: '' }

export default function Courses({ facultyView = false }) {
  const { user } = useAuth()
  const toast = useToast()
  const canEdit = user?.role === 'ROLE_ADMIN'

  const [data, setData] = useState(null)
  const [facultyList, setFacultyList] = useState([])
  const [filters, setFilters] = useState({ search: '', semester: '' })
  const [page, setPage] = useState(0)
  const [loading, setLoading] = useState(true)
  const debounceRef = useRef()

  const [formOpen, setFormOpen] = useState(false)
  const [editing, setEditing] = useState(null)
  const [form, setForm] = useState(blankForm)
  const [saving, setSaving] = useState(false)

  const [enrollCourse, setEnrollCourse] = useState(null)
  const [allStudents, setAllStudents] = useState([])
  const [enrolledIds, setEnrolledIds] = useState(new Set())
  const [enrollLoading, setEnrollLoading] = useState(false)
  const [enrolling, setEnrolling] = useState(false)

  const [deleteTarget, setDeleteTarget] = useState(null)
  const [deleting, setDeleting] = useState(false)

  useEffect(() => {
    if (!canEdit) return
    client.get('/faculty', { params: { size: 200 } })
      .then((res) => setFacultyList(res.data.data.content))
      .catch(() => {})
  }, [canEdit])

  const fetchCourses = useCallback(async (opts = {}) => {
    setLoading(true)
    try {
      const params = {
        page: opts.page ?? page,
        size: 8,
        sortBy: 'id',
        sortDir: 'asc',
      }
      if (user?.role === 'ROLE_FACULTY') params.facultyId = user.facultyId
      const f = opts.filters ?? filters
      if (f.search) params.search = f.search
      if (f.semester) params.semester = f.semester
      const res = await client.get('/courses', { params })
      setData(res.data.data)
    } catch (err) {
      toast.error(getErrorMessage(err))
    } finally {
      setLoading(false)
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [page, filters])

  useEffect(() => { fetchCourses() }, [fetchCourses])

  const onSearch = (value) => {
    clearTimeout(debounceRef.current)
    debounceRef.current = setTimeout(() => {
      setPage(0)
      fetchCourses({ filters: { ...filters, search: value }, page: 0 })
    }, 400)
    setFilters({ ...filters, search: value })
  }

  const onSemFilter = (e) => {
    const next = { ...filters, semester: e.target.value }
    setFilters(next)
    setPage(0)
    fetchCourses({ filters: next, page: 0 })
  }

  const openCreate = () => { setEditing(null); setForm(blankForm); setFormOpen(true) }

  const openEdit = (c) => {
    setEditing(c)
    setForm({
      courseCode: c.courseCode || '',
      courseName: c.courseName || '',
      credits: c.credits || 3,
      semester: c.semester || 1,
      facultyId: c.facultyId ? String(c.facultyId) : '',
    })
    setFormOpen(true)
  }

  const save = async (e) => {
    e.preventDefault()
    setSaving(true)
    const payload = {
      courseCode: form.courseCode,
      courseName: form.courseName,
      credits: Number(form.credits),
      semester: Number(form.semester),
      facultyId: form.facultyId ? Number(form.facultyId) : null,
    }
    try {
      if (editing) {
        await client.put(`/courses/${editing.id}`, payload)
        toast.success('Course updated')
      } else {
        await client.post('/courses', payload)
        toast.success('Course created')
      }
      setFormOpen(false)
      fetchCourses()
    } catch (err) {
      toast.error(getErrorMessage(err))
    } finally {
      setSaving(false)
    }
  }

  const openEnroll = async (course) => {
    setEnrollCourse(course)
    setEnrollLoading(true)
    setEnrolledIds(new Set())
    setAllStudents([])
    try {
      const [enrolledRes, allRes] = await Promise.all([
        client.get(`/courses/${course.id}/students`),
        client.get('/students', { params: { size: 500, status: 'ACTIVE' } }),
      ])
      setEnrolledIds(new Set(enrolledRes.data.data.map((s) => s.id)))
      setAllStudents(allRes.data.data.content)
    } catch (err) {
      toast.error(getErrorMessage(err))
      setEnrollCourse(null)
    } finally {
      setEnrollLoading(false)
    }
  }

  const toggleStudent = (id) => {
    const next = new Set(enrolledIds)
    next.has(id) ? next.delete(id) : next.add(id)
    setEnrolledIds(next)
  }

  const saveEnrollment = async () => {
    setEnrolling(true)
    try {
      await client.put(`/courses/${enrollCourse.id}/assign-students`, [...enrolledIds])
      toast.success(`Enrollment saved for ${enrollCourse.courseCode} (${enrolledIds.size} students)`)
      setEnrollCourse(null)
    } catch (err) {
      toast.error(getErrorMessage(err))
    } finally {
      setEnrolling(false)
    }
  }

  const confirmDelete = async () => {
    setDeleting(true)
    try {
      await client.delete(`/courses/${deleteTarget.id}`)
      toast.success(`${deleteTarget.courseCode} deleted`)
      setDeleteTarget(null)
      fetchCourses()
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
          <h1>{facultyView ? 'My Courses' : 'Courses'}</h1>
          <p className="page-subtitle">
            {facultyView ? `Courses assigned to you (${user?.name || ''})` : 'Course catalog, faculty assignment and student enrollment'}
          </p>
        </div>
        {canEdit && (
          <button className="btn btn-primary" onClick={openCreate}>
            <Icon name="plus" size={15} /> Add course
          </button>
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
              placeholder="Search by code or name…"
              value={filters.search}
              onChange={(e) => onSearch(e.target.value)}
              style={{ paddingLeft: 34 }}
            />
          </div>
          <select className="input" value={filters.semester} onChange={onSemFilter}>
            <option value="">All semesters</option>
            {[1, 2, 3, 4, 5, 6, 7, 8].map((s) => <option key={s} value={s}>Sem {s}</option>)}
          </select>
        </div>

        {loading ? (
          <Spinner />
        ) : !data?.content?.length ? (
          <EmptyState icon="courses" title="No courses found" subtitle={facultyView ? "You haven't been assigned any courses yet." : 'Try adjusting your search.'} />
        ) : (
          <>
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Course</th>
                    <th>Credits</th>
                    <th>Semester</th>
                    <th>Instructor</th>
                    <th style={{ textAlign: 'right' }}>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {data.content.map((c) => (
                    <tr key={c.id}>
                      <td>
                        <div className="cell-main">{c.courseName}</div>
                        <div className="cell-sub"><span className="badge badge-info" style={{ marginTop: 3 }}>{c.courseCode}</span></div>
                      </td>
                      <td>{c.credits}</td>
                      <td>{c.semester}</td>
                      <td>{c.facultyName || <span className="muted">Unassigned</span>}</td>
                      <td>
                        <div className="row-actions">
                          {(canEdit || user?.role === 'ROLE_FACULTY') && (
                            <button className="btn btn-secondary btn-sm" onClick={() => openEnroll(c)}>
                              <Icon name="users" size={13} /> Enroll
                            </button>
                          )}
                          {canEdit && (
                            <>
                              <button className="btn-icon" title="Edit" onClick={() => openEdit(c)}>
                                <Icon name="edit" size={15} />
                              </button>
                              <button className="btn-icon danger" title="Delete" onClick={() => setDeleteTarget(c)}>
                                <Icon name="trash" size={15} />
                              </button>
                            </>
                          )}
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <div className="table-footer">
              <span className="table-count">
                {data.totalElements} course{data.totalElements !== 1 && 's'} · page {data.number + 1} of {data.totalPages || 1}
              </span>
              <Pagination page={data.number} totalPages={data.totalPages} onChange={(p) => setPage(p)} />
            </div>
          </>
        )}
      </div>

      {formOpen && (
        <Modal
          title={editing ? `Edit ${editing.courseCode}` : 'Add new course'}
          onClose={() => setFormOpen(false)}
          footer={
            <>
              <button className="btn btn-secondary" onClick={() => setFormOpen(false)} disabled={saving}>Cancel</button>
              <button className="btn btn-primary" form="course-form" disabled={saving}>
                {saving ? 'Saving…' : editing ? 'Save changes' : 'Create course'}
              </button>
            </>
          }
        >
          <form id="course-form" onSubmit={save}>
            <div className="form-grid">
              <div className="form-field">
                <label>Course code <span className="req">*</span></label>
                <input className="input" required maxLength={20} placeholder="CS101" value={form.courseCode}
                  onChange={(e) => setForm({ ...form, courseCode: e.target.value })} />
              </div>
              <div className="form-field full">
                <label>Course name <span className="req">*</span></label>
                <input className="input" required value={form.courseName}
                  onChange={(e) => setForm({ ...form, courseName: e.target.value })} />
              </div>
              <div className="form-field">
                <label>Credits <span className="req">*</span></label>
                <select className="input" value={form.credits}
                  onChange={(e) => setForm({ ...form, credits: e.target.value })}>
                  {[1, 2, 3, 4, 5, 6].map((n) => <option key={n} value={n}>{n}</option>)}
                </select>
              </div>
              <div className="form-field">
                <label>Semester <span className="req">*</span></label>
                <select className="input" value={form.semester}
                  onChange={(e) => setForm({ ...form, semester: e.target.value })}>
                  {[1, 2, 3, 4, 5, 6, 7, 8].map((s) => <option key={s} value={s}>{s}</option>)}
                </select>
              </div>
              <div className="form-field full">
                <label>Assign faculty</label>
                <select className="input" value={form.facultyId}
                  onChange={(e) => setForm({ ...form, facultyId: e.target.value })}>
                  <option value="">Unassigned</option>
                  {facultyList.map((f) => <option key={f.id} value={f.id}>{f.name}</option>)}
                </select>
              </div>
            </div>
          </form>
        </Modal>
      )}

      {enrollCourse && (
        <Modal
          title={`Enroll students · ${enrollCourse.courseCode}`}
          onClose={() => setEnrollCourse(null)}
          size="modal-lg"
          footer={
            <>
              <span className="muted" style={{ marginRight: 'auto', fontSize: 13 }}>
                {enrolledIds.size} selected
              </span>
              <button className="btn btn-secondary" onClick={() => setEnrollCourse(null)} disabled={enrolling}>Cancel</button>
              <button className="btn btn-primary" onClick={saveEnrollment} disabled={enrolling}>
                {enrolling ? 'Saving…' : 'Save enrollment'}
              </button>
            </>
          }
        >
          {enrollLoading ? (
            <Spinner />
          ) : (
            <>
              <p className="muted mb-2" style={{ fontSize: 13 }}>
                Select all students who should be enrolled in this course. Saving replaces the existing roster.
              </p>
              <div className="enroll-list">
                {allStudents.map((s) => (
                  <label key={s.id} className={`enroll-row ${enrolledIds.has(s.id) ? 'selected' : ''}`}>
                    <span className="enroll-check">{enrolledIds.has(s.id) && <Icon name="check" size={12} />}</span>
                    <input type="checkbox" hidden checked={enrolledIds.has(s.id)} onChange={() => toggleStudent(s.id)} />
                    <div>
                      <div className="cell-main" style={{ fontSize: 13.5 }}>{s.name}</div>
                      <div className="cell-sub">{s.rollNumber}</div>
                    </div>
                    <span className="badge badge-purple" style={{ marginLeft: 'auto' }}>{s.departmentCode}</span>
                  </label>
                ))}
              </div>
            </>
          )}
        </Modal>
      )}

      {deleteTarget && (
        <ConfirmDialog
          title="Delete course?"
          message={`This permanently removes ${deleteTarget.courseCode} — ${deleteTarget.courseName}, including its attendance and marks records.`}
          busy={deleting}
          onCancel={() => setDeleteTarget(null)}
          onConfirm={confirmDelete}
        />
      )}
    </>
  )
}
