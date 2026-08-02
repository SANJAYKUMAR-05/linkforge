import StatCard from './StatCard'

export default function AnalyticsPanel({
  stats,
  loading,
  error,
  onRefresh,
  disabled,
  disableLoading,
  confirmDisable,
  onToggleConfirm,
  onCancelConfirm,
}) {
  const statusLabel = stats ? (stats.disabled ? 'Disabled' : 'Active') : 'Pending'
  const statusVariant = stats ? (stats.disabled ? 'disabled' : 'active') : ''
  const statusCaption = stats
    ? stats.disabled
      ? 'Link is disabled'
      : 'Link is active'
    : 'Waiting for stats'

  return (
    <section className="analytics-panel" aria-labelledby="analytics-heading">
      <div className="analytics-panel-header">
        <div>
          <p className="section-label">Analytics</p>
          <h2 id="analytics-heading">Link performance</h2>
        </div>

        <div className="analytics-panel-actions">
          <button
            type="button"
            className="secondary"
            onClick={onRefresh}
            disabled={loading}
          >
            {loading ? 'Refreshing…' : 'Refresh Analytics'}
          </button>
          <button
            type="button"
            className="danger"
            onClick={onToggleConfirm}
            disabled={disableLoading || disabled}
          >
            {confirmDisable ? 'Confirm Disable' : 'Disable Link'}
          </button>
          {confirmDisable ? (
            <button type="button" className="secondary" onClick={onCancelConfirm}>
              Cancel
            </button>
          ) : null}
        </div>
      </div>

      {error ? <p className="panel-error">{error}</p> : null}

      <div className="stats-grid">
        <StatCard
          label="Total Clicks"
          value={loading && !stats ? 'Loading…' : stats?.clickCount ?? '—'}
          caption="Redis-backed count"
        />
        <StatCard
          label="Status"
          value={statusLabel}
          caption={statusCaption}
          variant={statusVariant}
        />
        <StatCard
          label="Created"
          value={stats?.createdAt ?? '—'}
          caption="UTC timestamp"
        />
        <StatCard
          label="Expires"
          value={stats?.expiresAt ?? 'No expiration'}
          caption="Optional expiry"
        />
      </div>
    </section>
  )
}
