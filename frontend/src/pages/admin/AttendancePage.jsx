import { useEffect, useState } from 'react'
import client, { getErrorMessage } from '../../api/client'
import { useAuth } from '../../context/AuthContext'
import { useToast } from '../../context/ToastContext'
import Icon from '../../components/Icons'
import { Spinner, EmptyState, StatusBadge, fmtDate } from '../../components/ui'
import { ProgressRing } from '../../components/StatCard'

export default function AttendancePage() {
  const { user } = useAuth()
  const toast = useToast()
  const canMark = user?.role === 'ROLE_ADMIN' || user?.role === 'ROLE_FACULTY'

  const [courses, setCourses] = useState([])

  // Mark attendance form
  const [markForm, setMarkForm] = useState({ courseId: '', studentId: '', date: new Date().toISOString().slice(0, 10), status: 'PRESENT' })
  const [markStudents, setMarkStudents] = useState([])
  const [loadingMarkRoster, setLoadingMarkRoster] = useState(false)
  const [marking, setMarking] = useState(false)

  // Report form
  const [reportForm, setReportForm] = useState({ courseId: '', studentId: '' })
  const [reportStudents, setReportStudents] = useState([])
  const [loadingReportRoster, setLoadingReportRoster] = useState(false)
  const [percentage, setPercentage] = useState(null)
  const [records, setRecords] = useState(null)
  const [loadingReport, setLoadingReport] = useState(false)

  useEffect(() => {
    const params = user?.role === 'ROLE_FACULTY' && user.facultyId ? { facultyId: user.facultyId, size: 200 } : { size: 200 }
    client.get('/courses', { params }).then((res) => setCourses(res.data.data.content)).catch(() => {})
  }, [user])

  const loadRoster = async (courseId, setter, loader) => {
    if (!courseId) { setter([]); return }
    loader(true)
    try {
      const res = await client.get(`/courses/${courseId}/students`)
      setter(res.data.data)
    } catch (err) {
      toast.error(getErrorMessage(err))
      setter([])
    } finally {
      loader(false)
    }
  }

  const mark = async (e) => {
    e.preventDefault()
    setMarking(true)
    try {
      await client.post('/attendance', {
        studentId: Number(markForm.studentId),
        courseId: Number(markForm.courseId),
        date: markForm.date,
        status: markForm.status,
      })
      toast.success('Attendance marked')
    } catch (err) {
      toast.error(getErrorMessage(err))
    } finally {
      setMarking(false)
    }
  }

  const loadReport = async () => {
    const sid = Number(reportForm.studentId)
    if (!sid) return
    setLoadingReport(true)
    try {
      const [pctRes, histRes] = await Promise.all([
        client.get(`/attendance/student/${sid}/percentage`),
        client.get(`/attendance/student/${sid}`),
      ])
      setPercentage(pctRes.data.data)
      setRecords(histRes.data.data)
    } catch (err) {
      toast.error(getErrorMessage(err))
    } finally {
      setLoadingReport(false)
    }
  }

  return (
    <>
      <div className="page-header">
        <div>
          <h1>Attendance</h1>
          <p className="page-subtitle">{canMark ? 'Mark daily attendance and review student reports' : 'Review student attendance reports'}</p>
        </div>
      </div>

      <div className="two-col">
        {canMark && (
          <div className="card card-pad">
            <h3 className="card-title">Mark attendance</h3>
            <form onSubmit={mark}>
              <div className="form-field mb-2">
                <label>Course <span className="req">*</span></label>
                <select className="input" required value={markForm.courseId}
                  onChange={(e) => {
                    setMarkForm({ ...markForm, courseId: e.target.value, studentId: '' })
                    loadRoster(e.target.value, setMarkStudents, setLoadingMarkRoster)
                  }}>
                  <option value="">Select course…</option>
                  {courses.map((c) => (
                    <option key={c.id} value={c.id}>{c.courseCode} — {c.courseName}</option>
                  ))}
                </select>
              </div>

              <div className="form-field mb-2">
                <label>Student <span className="req">*</span></label>
                <select className="input" required value={markForm.studentId} disabled={!markForm.courseId}
                  onChange={(e) => setMarkForm({ ...markForm, studentId: e.target.value })}>
                  <option value="">
                    {!markForm.courseId
                      ? 'Pick a course first…'
                      : loadingMarkRoster
                        ? 'Loading roster…'
                        : markStudents.length
                          ? 'Select student…'
                          : 'No students enrolled'}
                  </option>
                  {markStudents.map((s) => (
                    <option key={s.id} value={s.id}>{s.rollNumber} — {s.name}</option>
                  ))}
                </select>
              </div>

              <div className="form-field mb-2">
                <label>Date <span className="req">*</span></label>
                <input className="input" type="date" required max={new Date().toISOString().slice(0, 10)}
                  value={markForm.date}
                  onChange={(e) => setMarkForm({ ...markForm, date: e.target.value })} />
              </div>

              <div className="form-field">
                <label>Status <span className="req">*</span></label>
                <div className="radio-pills">
                  {[['PRESENT', 'p'], ['ABSENT', 'a'], ['LATE', 'l']].map(([val, cls]) => (
                    <div key={val}
                      className={`radio-pill ${markForm.status === val ? `checked-${cls}` : ''}`}
                      onClick={() => setMarkForm({ ...markForm, status: val })}>
                      {val}
                    </div>
                  ))}
                </div>
              </div>

              <button className="btn btn-primary mt-3" style={{ width: '100%' }}
                disabled={marking || !markForm.courseId || !markForm.studentId}>
                {marking ? 'Saving…' : 'Save attendance record'}
              </button>
            </form>
          </div>
        )}

        <div className="card card-pad" style={{ flex: canMark ? 1 : 'none' }}>
          <h3 className="card-title">Attendance report</h3>

          <div style={{ display: 'flex', gap: 10, marginBottom: 10 }}>
            <select className="input" style={{ flex: 1 }} value={reportForm.courseId}
              onChange={(e) => {
                setReportForm({ courseId: e.target.value, studentId: '' })
                setRecords(null)
                setPercentage(null)
                loadRoster(e.target.value, setReportStudents, setLoadingReportRoster)
              }}>
              <option value="">Select course…</option>
              {courses.map((c) => (
                <option key={c.id} value={c.id}>{c.courseCode} — {c.courseName}</option>
              ))}
            </select>

            <select className="input" style={{ flex: 1 }} value={reportForm.studentId} disabled={!reportForm.courseId}
              onChange={(e) => setReportForm({ ...reportForm, studentId: e.target.value })}>
              <option value="">
                {!reportForm.courseId
                  ? 'Pick a course first…'
                  : loadingReportRoster
                    ? 'Loading roster…'
                    : reportStudents.length
                      ? 'Select student…'
                      : 'No students enrolled'}
              </option>
              {reportStudents.map((s) => (
                <option key={s.id} value={s.id}>{s.rollNumber} — {s.name}</option>
              ))}
            </select>

            <button className="btn btn-primary" onClick={loadReport} disabled={!reportForm.studentId || loadingReport}>
              Load
            </button>
          </div>

          {loadingReport ? (
            <Spinner />
          ) : records ? (
            <>
              <div className="card" style={{ boxShadow: 'none', padding: 16, display: 'flex', alignItems: 'center', gap: 20, marginBottom: 16, background: '#f8fafc' }}>
                <ProgressRing percent={percentage ?? 0} />
                <div>
                  <div style={{ fontWeight: 700, fontSize: 15 }}>Overall attendance</div>
                  <div className="muted" style={{ fontSize: 13 }}>{records.length} session{records.length !== 1 && 's'} recorded</div>
                </div>
              </div>
              {!records.length ? (
                <EmptyState title="No attendance yet" subtitle="Records will appear once marked." />
              ) : (
                <div className="table-wrap" style={{ maxHeight: 320, overflowY: 'auto' }}>
                  <table className="data-table">
                    <thead><tr><th>Date</th><th>Course</th><th>Status</th></tr></thead>
                    <tbody>
                      {records.map((r) => (
                        <tr key={r.id}>
                          <td>{fmtDate(r.date)}</td>
                          <td>{r.courseCode}</td>
                          <td><StatusBadge value={r.status} /></td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </>
          ) : (
            <EmptyState icon="attendance" title="View a report" subtitle="Pick a course and student, then load their attendance percentage and full history." />
          )}
        </div>
      </div>

      <p className="muted mt-3" style={{ fontSize: 12.5, display: 'flex', alignItems: 'center', gap: 6 }}>
        <Icon name="check" size={13} /> Duplicate records for the same student, course and date are updated automatically by the backend.
      </p>
    </>
  )
}
