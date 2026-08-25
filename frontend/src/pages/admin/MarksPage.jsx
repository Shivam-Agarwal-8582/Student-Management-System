import { useEffect, useState } from 'react'
import client, { getErrorMessage } from '../../api/client'
import { useAuth } from '../../context/AuthContext'
import { useToast } from '../../context/ToastContext'
import { Spinner, EmptyState, GradeChip } from '../../components/ui'

export default function MarksPage() {
  const { user } = useAuth()
  const toast = useToast()
  const canUpload = user?.role === 'ROLE_ADMIN' || user?.role === 'ROLE_FACULTY'

  const [courses, setCourses] = useState([])

  const [uploadForm, setUploadForm] = useState({ courseId: '', studentId: '', internal: '', external: '' })
  const [uploadStudents, setUploadStudents] = useState([])
  const [loadingRoster, setLoadingRoster] = useState(false)
  const [uploading, setUploading] = useState(false)

  const [viewForm, setViewForm] = useState({ courseId: '', studentId: '' })
  const [viewStudents, setViewStudents] = useState([])
  const [loadingViewRoster, setLoadingViewRoster] = useState(false)
  const [results, setResults] = useState(null)
  const [gpa, setGpa] = useState(null)
  const [loadingResults, setLoadingResults] = useState(false)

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

  const upload = async (e) => {
    e.preventDefault()
    setUploading(true)
    try {
      await client.post('/marks', {
        studentId: Number(uploadForm.studentId),
        courseId: Number(uploadForm.courseId),
        internalMarks: Number(uploadForm.internal),
        externalMarks: Number(uploadForm.external),
      })
      toast.success('Marks uploaded — grade & CGPA recalculated')
      setUploadForm({ ...uploadForm, studentId: '', internal: '', external: '' })
    } catch (err) {
      toast.error(getErrorMessage(err))
    } finally {
      setUploading(false)
    }
  }

  const loadResults = async () => {
    setLoadingResults(true)
    try {
      const sid = Number(viewForm.studentId)
      const [marksRes, gpaRes] = await Promise.all([
        client.get(`/marks/student/${sid}`),
        client.get(`/marks/student/${sid}/gpa`),
      ])
      setResults(marksRes.data.data)
      setGpa(gpaRes.data.data)
    } catch (err) {
      toast.error(getErrorMessage(err))
    } finally {
      setLoadingResults(false)
    }
  }

  return (
    <>
      <div className="page-header">
        <div>
          <h1>Marks</h1>
          <p className="page-subtitle">{canUpload ? 'Upload scores — grades and GPA are computed automatically' : 'Review published results'}</p>
        </div>
      </div>

      <div className="two-col">
        {canUpload && (
          <div className="card card-pad">
            <h3 className="card-title">Upload marks</h3>
            <form onSubmit={upload}>
              <div className="form-field mb-2">
                <label>Course <span className="req">*</span></label>
                <select className="input" required value={uploadForm.courseId}
                  onChange={(e) => {
                    setUploadForm({ ...uploadForm, courseId: e.target.value, studentId: '' })
                    loadRoster(e.target.value, setUploadStudents, setLoadingRoster)
                  }}>
                  <option value="">Select course…</option>
                  {courses.map((c) => (
                    <option key={c.id} value={c.id}>{c.courseCode} — {c.courseName}</option>
                  ))}
                </select>
              </div>

              <div className="form-field mb-2">
                <label>Student <span className="req">*</span></label>
                <select className="input" required value={uploadForm.studentId} disabled={!uploadForm.courseId}
                  onChange={(e) => setUploadForm({ ...uploadForm, studentId: e.target.value })}>
                  <option value="">
                    {!uploadForm.courseId
                      ? 'Pick a course first…'
                      : loadingRoster
                        ? 'Loading roster…'
                        : uploadStudents.length
                          ? 'Select student…'
                          : 'No students enrolled'}
                  </option>
                  {uploadStudents.map((s) => (
                    <option key={s.id} value={s.id}>{s.rollNumber} — {s.name}</option>
                  ))}
                </select>
              </div>

              <div style={{ display: 'flex', gap: 12 }}>
                <div className="form-field mb-2" style={{ flex: 1 }}>
                  <label>Internal (0–40) <span className="req">*</span></label>
                  <input className="input" type="number" required min={0} max={40} step="0.5"
                    placeholder="35" value={uploadForm.internal}
                    onChange={(e) => setUploadForm({ ...uploadForm, internal: e.target.value })} />
                </div>
                <div className="form-field mb-2" style={{ flex: 1 }}>
                  <label>External (0–60) <span className="req">*</span></label>
                  <input className="input" type="number" required min={0} max={60} step="0.5"
                    placeholder="52" value={uploadForm.external}
                    onChange={(e) => setUploadForm({ ...uploadForm, external: e.target.value })} />
                </div>
              </div>

              <button className="btn btn-primary mt-1" style={{ width: '100%' }}
                disabled={uploading || !uploadForm.courseId || !uploadForm.studentId}>
                {uploading ? 'Uploading…' : 'Save marks'}
              </button>
            </form>

            <p className="muted mt-3" style={{ fontSize: 12.5 }}>
              Grading: A ≥ 90 · B ≥ 80 · C ≥ 70 · D ≥ 60 · F below 60. Re-uploading for the same course updates the record.
            </p>
          </div>
        )}

        <div className="card card-pad" style={{ flex: canUpload ? 1 : 'none' }}>
          <h3 className="card-title">Result sheet</h3>

          <div style={{ display: 'flex', gap: 10, marginBottom: 10 }}>
            <select className="input" style={{ flex: 1 }} value={viewForm.courseId}
              onChange={(e) => {
                setViewForm({ courseId: e.target.value, studentId: '' })
                setResults(null); setGpa(null)
                loadRoster(e.target.value, setViewStudents, setLoadingViewRoster)
              }}>
              <option value="">Select course…</option>
              {courses.map((c) => (
                <option key={c.id} value={c.id}>{c.courseCode} — {c.courseName}</option>
              ))}
            </select>

            <select className="input" style={{ flex: 1 }} value={viewForm.studentId} disabled={!viewForm.courseId}
              onChange={(e) => { setViewForm({ ...viewForm, studentId: e.target.value }); setResults(null); setGpa(null) }}>
              <option value="">
                {!viewForm.courseId
                  ? 'Pick a course first…'
                  : loadingViewRoster
                    ? 'Loading roster…'
                    : viewStudents.length
                      ? 'Select student…'
                      : 'No students enrolled'}
              </option>
              {viewStudents.map((s) => (
                <option key={s.id} value={s.id}>{s.rollNumber} — {s.name}</option>
              ))}
            </select>

            <button className="btn btn-primary" onClick={loadResults} disabled={!viewForm.studentId || loadingResults}>
              Load
            </button>
          </div>

          {loadingResults ? (
            <Spinner />
          ) : results ? (
            <>
              <div className="card mt-2" style={{ boxShadow: 'none', padding: 16, background: '#f8fafc', display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                <div>
                  <div style={{ fontWeight: 700 }}>Cumulative GPA</div>
                  <div className="muted" style={{ fontSize: 13 }}>{results.length} graded course{results.length !== 1 && 's'}</div>
                </div>
                <div style={{ fontSize: 26, fontWeight: 800, color: '#4f46e5' }}>{gpa != null ? gpa.toFixed(2) : '—'}</div>
              </div>

              {!results.length ? (
                <EmptyState title="No marks yet" subtitle="Records appear once faculty upload scores." />
              ) : (
                <div className="table-wrap mt-2">
                  <table className="data-table">
                    <thead>
                      <tr><th>Course</th><th>Internal</th><th>External</th><th>Total</th><th>Grade</th><th>GPA</th></tr>
                    </thead>
                    <tbody>
                      {results.map((r) => (
                        <tr key={r.id}>
                          <td>
                            <div className="cell-main">{r.courseCode}</div>
                            <div className="cell-sub">{r.courseName}</div>
                          </td>
                          <td>{r.internalMarks}</td>
                          <td>{r.externalMarks}</td>
                          <td><strong>{r.totalMarks}</strong>/100</td>
                          <td><GradeChip grade={r.grade} /></td>
                          <td>{r.gpa?.toFixed(1)}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </>
          ) : (
            <EmptyState icon="marks" title="No student selected" subtitle="Pick a course and student to fetch their result sheet." />
          )}
        </div>
      </div>
    </>
  )
}
