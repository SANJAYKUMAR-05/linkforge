export default function StatCard({ label, value, caption, variant }) {
  return (
    <article className={`stat-card ${variant || ''}`}>
      <div className="stat-card-title">
        <p>{label}</p>
        {caption ? <span>{caption}</span> : null}
      </div>
      <div className="stat-card-value">{value}</div>
    </article>
  )
}
