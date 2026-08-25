import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import client from '../../api/client'
import { useAuth } from '../../context/AuthContext'
import StatCard from '../../components/StatCard'
import { Spinner, EmptyState } from '../../components/ui'

export default function FacultyDashboard() {
  const { user } = useAuth()
  const [data, setData] = useState(null)

  useEffect(() => {
    if (!user?.facultyId) return
    client.get(`/dashboard/faculty/${user.facultyId}`)
      .then((res) => setData(res.data.data))
      .catch(() => {})
  }, [user])

  return (
    <>
      <div className="dash-banner">
        <div>
          <h2>Hello, {user?.name || 'Faculty'} 👋</h2>
          <p>Here's your teaching overview for today.</p>
        </div>
        <div style={{ display: 'flex', gap: 10, zIndex: 1 }}>
          <Link to="/faculty/attendance" className="btn btn-sm" style={{ background: 'rgba(255,255,255,.18)', color: '#fff' }}>
            Mark attendance
          </Link>
          <Link to="/faculty/marks" className="btn btn-secondary btn-sm">Upload marks</Link>
        </div>
      </div>

      {!data ? (
        <Spinner />
      ) : (
        <>
          <div className="grid-stats">
            <StatCard icon="courses" label="Assigned Courses" value={data.assignedCourses?.length ?? 0} tone="indigo" />
            <StatCard icon="clock" label="Classes Today" value={data.todaysClassesCount} tone="blue" />
            <StatCard icon="attendance" label="Pending Attendance" value={data.pendingAttendanceCount} tone={data.pendingAttendanceCount ? 'amber' : 'green'} />
          </div>

          <div className="card card-pad">
            <h3 className="card-title">My assigned courses</h3>
            {!data.assignedCourses?.length ? (
              <EmptyState icon="courses" title="No courses assigned yet" subtitle="The admin will assign courses to you soon." />
            ) : (
              <div className="course-grid">
                {data.assignedCourses.map((c) => (
                  <div key={c.id} className="card course-tile">
                    <span className="course-code-pill">{c.courseCode}</span>
                    <div className="course-name">{c.courseName}</div>
                    <div className="course-meta">
                      <span>Semester {c.semester} · {c.credits} credits</span>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </>
      )}
    </>
  )
}
