import { useEffect, useState } from 'react'
import client from '../../api/client'
import { useAuth } from '../../context/AuthContext'
import { Spinner, EmptyState, GradeChip } from '../../components/ui'

export default function StudentResults() {
  const { user } = useAuth()
  const [results, setResults] = useState(null)
  const [gpa, setGpa] = useState(null)
  const [semesterFilter, setSemesterFilter] = useState('')

  useEffect(() => {
    if (!user?.studentId) return
    client.get(`/marks/student/${user.studentId}`).then((res) => setResults(res.data.data)).catch(() => {})
    client.get(`/marks/student/${user.studentId}/gpa`).then((res) => setGpa(res.data.data)).catch(() => {})
  }, [user])

  if (!user?.studentId) {
    return <EmptyState title="Profile incomplete" subtitle="No student profile is linked to this account." />
  }
  if (!results) return <Spinner />

  const filtered = semesterFilter ? results.filter((r) => r.semester === Number(semesterFilter)) : results

  return (
    <>
      <div className="page-header">
        <div>
          <h1>Results</h1>
          <p className="page-subtitle">All published grades and your cumulative GPA</p>
        </div>
        <select className="input" style={{ width: 180 }} value={semesterFilter}
          onChange={(e) => setSemesterFilter(e.target.value)}>
          <option value="">All semesters</option>
          {[1, 2, 3, 4, 5, 6, 7, 8].map((s) => <option key={s} value={s}>Semester {s}</option>)}
        </select>
      </div>

      <div className="card stat-card mb-2" style={{ maxWidth: 320 }}>
        <span className="stat-icon" style={{ background: '#ecfdf5', color: '#059669' }}>⭐</span>
        <div>
          <div className="stat-value">{gpa != null ? gpa.toFixed(2) : '—'}</div>
          <div className="stat-label">Cumulative GPA · 4.0 scale</div>
        </div>
      </div>

      {!results.length ? (
        <EmptyState icon="marks" title="No results yet" subtitle="Grades appear here as soon as faculty upload marks." />
      ) : !filtered.length ? (
        <EmptyState icon="marks" title="Nothing in this semester yet" />
      ) : (
        <div className="card table-wrap">
          <table className="data-table">
            <thead>
              <tr><th>Course</th><th>Internal /40</th><th>External /60</th><th>Total /100</th><th>Grade</th><th>GPA</th></tr>
            </thead>
            <tbody>
              {filtered.map((r) => (
                <tr key={r.id}>
                  <td>
                    <div className="cell-main">{r.courseCode}</div>
                    <div className="cell-sub">{r.courseName}</div>
                  </td>
                  <td>{r.internalMarks}</td>
                  <td>{r.externalMarks}</td>
                  <td><strong>{r.totalMarks}</strong></td>
                  <td><GradeChip grade={r.grade} /></td>
                  <td>{r.gpa?.toFixed(1)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </>
  )
}
