import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import client from '../../api/client'
import { useAuth } from '../../context/AuthContext'
import { ProgressRing } from '../../components/StatCard'
import { Spinner, EmptyState, GradeChip } from '../../components/ui'

export default function StudentDashboard() {
  const { user } = useAuth()
  const [data, setData] = useState(null)
  const [gpa, setGpa] = useState(null)

  useEffect(() => {
    if (!user?.studentId) return
    client.get(`/dashboard/student/${user.studentId}`).then((res) => setData(res.data.data)).catch(() => {})
    client.get(`/marks/student/${user.studentId}/gpa`).then((res) => setGpa(res.data.data)).catch(() => {})
  }, [user])

  if (!user?.studentId) {
    return <EmptyState title="Profile incomplete" subtitle="No student profile is linked to this account." />
  }

  return (
    <>
      <div className="dash-banner">
        <div>
          <h2>Hi {user.name || 'there'} 👋</h2>
          <p>{data ? `You're in semester ${data.currentSemester}. Keep it up!` : 'Loading your academic snapshot…'}</p>
        </div>
      </div>

      {!data ? (
        <Spinner />
      ) : (
        <>
          <div className="grid-stats">
            <div className="card stat-card" style={{ justifyContent: 'center' }}>
              <ProgressRing percent={data.attendancePercentage} />
              <div style={{ marginLeft: 14 }}>
                <div style={{ fontWeight: 700 }}>Attendance</div>
                <div className="stat-label">across all courses</div>
              </div>
            </div>
            <div className="card stat-card">
              <span className="stat-icon" style={{ background: '#f5f3ff', color: '#7c3aed' }}>🎓</span>
              <div>
                <div className="stat-value">{data.currentSemester}</div>
                <div className="stat-label">Current Semester</div>
              </div>
            </div>
            <div className="card stat-card">
              <span className="stat-icon" style={{ background: '#eef2ff', color: '#4f46e5' }}>📚</span>
              <div>
                <div className="stat-value">{data.enrolledCourses?.length ?? 0}</div>
                <div className="stat-label">Enrolled Courses</div>
              </div>
            </div>
            <div className="card stat-card">
              <span className="stat-icon" style={{ background: '#ecfdf5', color: '#059669' }}>⭐</span>
              <div>
                <div className="stat-value">{gpa != null ? gpa.toFixed(2) : '—'}</div>
                <div className="stat-label">Cumulative GPA</div>
              </div>
            </div>
          </div>

          <div className="two-col">
            <div className="card card-pad">
              <h3 className="card-title">Enrolled courses</h3>
              {!data.enrolledCourses?.length ? (
                <EmptyState icon="bookOpen" title="No enrollments yet" />
              ) : (
                <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
                  {data.enrolledCourses.map((c) => (
                    <div key={c.id} className="card course-tile" style={{ flexDirection: 'row', alignItems: 'center', padding: '13px 16px' }}>
                      <span className="course-code-pill">{c.courseCode}</span>
                      <div style={{ flex: 1, minWidth: 0 }}>
                        <div className="course-name" style={{ whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>{c.courseName}</div>
                        <div className="course-meta" style={{ flexDirection: 'row', gap: 8 }}>
                          Sem {c.semester} · {c.credits} credits{c.facultyName ? ` · ${c.facultyName}` : ''}
                        </div>
                      </div>
                    </div>
                  ))}
                  <Link to="/student/courses" className="muted" style={{ fontSize: 13, textDecoration: 'none' }}>
                    View all courses →
                  </Link>
                </div>
              )}
            </div>

            <div className="card card-pad">
              <h3 className="card-title">Latest results</h3>
              {!data.results?.length ? (
                <EmptyState icon="marks" title="No results published yet" subtitle="Grades appear here as soon as faculty upload marks." />
              ) : (
                <div className="table-wrap">
                  <table className="data-table">
                    <thead><tr><th>Course</th><th>Total</th><th>Grade</th></tr></thead>
                    <tbody>
                      {data.results.map((r) => (
                        <tr key={r.id}>
                          <td>
                            <div className="cell-main">{r.courseCode}</div>
                            <div className="cell-sub">{r.courseName}</div>
                          </td>
                          <td><strong>{r.totalMarks}</strong>/100</td>
                          <td><GradeChip grade={r.grade} /></td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                  <Link to="/student/results" className="muted" style={{ fontSize: 13, display: 'inline-block', marginTop: 10, textDecoration: 'none' }}>
                    Full result sheet →
                  </Link>
                </div>
              )}
            </div>
          </div>
        </>
      )}
    </>
  )
}
