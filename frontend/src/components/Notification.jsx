export default function Notification({ type, message, onClose }) {
  if (!message) {
    return null
  }

  return (
    <div className={`notification ${type || 'info'}`} role="status" aria-live="polite">
      <p>{message}</p>
      {onClose ? (
        <button type="button" className="notification-close" onClick={onClose} aria-label="Dismiss notification">
          ×
        </button>
      ) : null}
    </div>
  )
}
