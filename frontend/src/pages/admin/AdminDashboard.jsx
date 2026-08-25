import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import client from '../../api/client'
import { useAuth } from '../../context/AuthContext'
import StatCard, { ProgressRing } from '../../components/StatCard'
import { Spinner } from '../../components/ui'

export default function AdminDashboard() {
  const { user } = useAuth()
  const [data, setData] = useState(null)

  useEffect(() => {
    client.get('/dashboard/admin').then((res) => setData(res.data.data)).catch(() => {})
  }, [])

  return (
    <>
      <div className="dash-banner">
        <div>
          <h2>Welcome back, {user?.name || 'Admin'} 👋</h2>
          <p>Here's what's happening across your institution today.</p>
        </div>
        <div style={{ display: 'flex', gap: 10, zIndex: 1 }}>
          <Link to="/admin/students" className="btn btn-secondary btn-sm">Manage students</Link>
          <Link to="/admin/courses" className="btn btn-sm" style={{ background: 'rgba(255,255,255,.18)', color: '#fff' }}>
            View courses
          </Link>
        </div>
      </div>

      {!data ? (
        <Spinner />
      ) : (
        <>
          <div className="grid-stats">
            <StatCard icon="students" label="Total Students" value={data.totalStudents} tone="indigo" />
            <StatCard icon="faculty" label="Faculty Members" value={data.totalFaculty} tone="purple" />
            <StatCard icon="courses" label="Active Courses" value={data.totalCourses} tone="blue" />
            <StatCard icon="trendingUp" label="Average CGPA" value={data.averageCgpa?.toFixed(2)} tone="amber" />
          </div>

          <div className="two-col">
            <div className="card card-pad" style={{ display: 'flex', alignItems: 'center', gap: 24 }}>
              <ProgressRing percent={data.averageAttendance} />
              <div>
                <h3 style={{ fontSize: 15.5 }}>Average Attendance</h3>
                <p className="muted mt-1" style={{ fontSize: 13, maxWidth: 260 }}>
                  Institution-wide attendance rate across all recorded sessions this term.
                </p>
              </div>
            </div>

            <div className="card card-pad">
              <h3 className="card-title">Quick actions</h3>
              <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
                <Link to="/admin/students" className="btn btn-secondary" style={{ justifyContent: 'flex-start' }}>
                  + Add or review students
                </Link>
                <Link to="/admin/faculty" className="btn btn-secondary" style={{ justifyContent: 'flex-start' }}>
                  + Onboard faculty member
                </Link>
                <Link to="/admin/courses" className="btn btn-secondary" style={{ justifyContent: 'flex-start' }}>
                  + Create course &amp; assign faculty
                </Link>
                <Link to="/admin/attendance" className="btn btn-secondary" style={{ justifyContent: 'flex-start' }}>
                  + Mark attendance
                </Link>
              </div>
            </div>
          </div>
        </>
      )}
    </>
  )
}
