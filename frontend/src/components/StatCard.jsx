import Icon from './Icons'

const TONES = {
  indigo: { bg: '#eef2ff', color: '#4f46e5' },
  green: { bg: '#ecfdf5', color: '#059669' },
  blue: { bg: '#eff6ff', color: '#2563eb' },
  amber: { bg: '#fffbeb', color: '#d97706' },
  purple: { bg: '#f5f3ff', color: '#7c3aed' },
  red: { bg: '#fef2f2', color: '#dc2626' },
}

export default function StatCard({ icon, label, value, tone = 'indigo' }) {
  const t = TONES[tone] || TONES.indigo
  return (
    <div className="card stat-card">
      <span className="stat-icon" style={{ background: t.bg, color: t.color }}>
        <Icon name={icon} size={21} />
      </span>
      <div>
        <div className="stat-value">{value ?? '—'}</div>
        <div className="stat-label">{label}</div>
      </div>
    </div>
  )
}

export function ProgressRing({ percent, label }) {
  const r = 46
  const c = 2 * Math.PI * r
  const pct = Math.min(100, Math.max(0, percent || 0))
  const color = pct >= 75 ? '#10b981' : pct >= 50 ? '#f59e0b' : '#ef4444'
  return (
    <div className="progress-ring-wrap">
      <svg width="110" height="110">
        <circle cx="55" cy="55" r={r} stroke="#e2e8f0" strokeWidth="9" fill="none" />
        <circle
          cx="55" cy="55" r={r}
          stroke={color}
          strokeWidth="9"
          fill="none"
          strokeLinecap="round"
          strokeDasharray={c}
          strokeDashoffset={c - (pct / 100) * c}
          style={{ transition: 'stroke-dashoffset 0.6s ease' }}
        />
      </svg>
      <div className="ring-value" style={{ color }}>
        {label ?? `${Math.round(pct)}%`}
      </div>
    </div>
  )
}
