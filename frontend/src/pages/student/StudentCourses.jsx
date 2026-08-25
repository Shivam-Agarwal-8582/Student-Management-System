import { useEffect, useState } from 'react'
import client from '../../api/client'
import { useAuth } from '../../context/AuthContext'
import { Spinner, EmptyState, StatusBadge, fmtDate } from '../../components/ui'

export default function StudentCourses() {
  const { user } = useAuth()
  const [data, setData] = useState(null)
  const [attendance, setAttendance] = useState(null)

  useEffect(() => {
    if (!user?.studentId) return
    client.get(`/dashboard/student/${user.studentId}`)
      .then(async (res) => {
        const dash = res.data.data
        setData(dash)
        try {
          const att = await client.get(`/attendance/student/${user.studentId}`)
          // group by course
          const byCourse = {}
          for (const r of att.data.data) {
            byCourse[r.courseCode] = byCourse[r.courseCode] || { present: 0, total: 0, last: null }
            byCourse[r.courseCode].total += 1
            if (r.status === 'PRESENT') byCourse[r.courseCode].present += 1
            if (!byCourse[r.courseCode].last || r.date > byCourse[r.courseCode].last) byCourse[r.courseCode].last = r.date
          }
          setAttendance(byCourse)
        } catch { /* ignore */ }
      })
      .catch(() => {})
  }, [user])

  if (!user?.studentId) {
    return <EmptyState title="Profile incomplete" subtitle="No student profile is linked to this account." />
  }
  if (!data) return <Spinner />

  return (
    <>
      <div className="page-header">
        <div>
          <h1>My Courses</h1>
          <p className="page-subtitle">Your enrolled courses with per-course attendance</p>
        </div>
      </div>

      {!data.enrolledCourses?.length ? (
        <EmptyState icon="bookOpen" title="No enrollments yet" subtitle="You'll see your courses here once the admin enrolls you." />
      ) : (
        <div className="course-grid" style={{ gridTemplateColumns: 'repeat(auto-fill, minmax(280px, 1fr))' }}>
          {data.enrolledCourses.map((c) => {
            const a = attendance?.[c.courseCode]
            const pct = a ? Math.round((a.present / a.total) * 100) : null
            return (
              <div key={c.id} className="card course-tile">
                <span className="course-code-pill">{c.courseCode}</span>
                <div className="course-name">{c.courseName}</div>
                <div className="course-meta">
                  <span>Semester {c.semester} · {c.credits} credits</span>
                  {c.facultyName && <span>Instructor: {c.facultyName}</span>}
                </div>
                {a ? (
                  <>
                    <div style={{ height: 7, borderRadius: 4, background: '#e2e8f0', overflow: 'hidden' }}>
                      <div style={{
                        width: `${pct}%`,
                        height: '100%',
                        borderRadius: 4,
                        background: pct >= 75 ? '#10b981' : pct >= 50 ? '#f59e0b' : '#ef4444',
                        transition: 'width .5s ease',
                      }} />
                    </div>
                    <div className="flex-between muted" style={{ fontSize: 12.5 }}>
                      <span>{pct}% attended ({a.present}/{a.total})</span>
                      <span>last: {fmtDate(a.last)}</span>
                    </div>
                  </>
                ) : (
                  <StatusBadge value="NO SESSIONS YET" />
                )}
              </div>
            )
          })}
        </div>
      )}
    </>
  )
}
