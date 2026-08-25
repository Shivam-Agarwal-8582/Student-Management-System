import Icon from './Icons'

export function Pagination({ page, totalPages, onChange }) {
  if (!totalPages || totalPages <= 1) return null
  const pages = []
  const start = Math.max(0, Math.min(page - 2, totalPages - 5))
  for (let i = start; i < Math.min(totalPages, start + 5); i++) pages.push(i)

  return (
    <div className="pagination">
      <button className="page-btn" disabled={page === 0} onClick={() => onChange(page - 1)}>
        <Icon name="chevronLeft" size={15} />
      </button>
      {pages.map((p) => (
        <button key={p} className={`page-btn ${p === page ? 'active' : ''}`} onClick={() => onChange(p)}>
          {p + 1}
        </button>
      ))}
      <button className="page-btn" disabled={page >= totalPages - 1} onClick={() => onChange(page + 1)}>
        <Icon name="chevronRight" size={15} />
      </button>
    </div>
  )
}

export function Spinner() {
  return (
    <div className="spinner-wrap">
      <div className="spinner" />
    </div>
  )
}

export function EmptyState({ icon = 'inbox', title = 'Nothing here yet', subtitle }) {
  return (
    <div className="empty-state">
      <div className="empty-icon"><Icon name={icon} size={24} /></div>
      <h3>{title}</h3>
      {subtitle && <p>{subtitle}</p>}
    </div>
  )
}

const STATUS_TONE = {
  ACTIVE: 'success',
  INACTIVE: 'neutral',
  GRADUATED: 'info',
  SUSPENDED: 'danger',
  PRESENT: 'success',
  ABSENT: 'danger',
  LATE: 'warning',
}

export function StatusBadge({ value }) {
  if (!value) return null
  const tone = STATUS_TONE[value.toUpperCase()] || 'neutral'
  return <span className={`badge badge-${tone}`}>{value}</span>
}

export function GradeChip({ grade }) {
  if (!grade) return null
  return <span className={`grade-chip grade-${grade}`}>{grade}</span>
}

export const initialsOf = (nameOrEmail = '?') =>
  nameOrEmail.split(/[\s@.]+/).filter(Boolean).slice(0, 2).map((s) => s[0].toUpperCase()).join('')

export const fmtDate = (iso) =>
  iso ? new Date(iso).toLocaleDateString(undefined, { year: 'numeric', month: 'short', day: 'numeric' }) : '—'
