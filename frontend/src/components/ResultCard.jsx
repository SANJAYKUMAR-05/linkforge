export default function ResultCard({ result, onCopy, onOpen, copyLabel, disabled }) {
  return (
    <section className="result-card" aria-live="polite">
      <div className="result-card-header">
        <div>
          <p className="section-label">Your Short Link</p>
          <h2>{result.shortUrl}</h2>
        </div>
        <div className="result-actions">
          <button type="button" onClick={onCopy} className="secondary">
            {copyLabel}
          </button>
          <button type="button" onClick={onOpen} disabled={disabled}>
            Open Link
          </button>
        </div>
      </div>

      <div className="result-summary">
        <div>
          <p className="label">Original destination</p>
          <a href={result.originalUrl} target="_blank" rel="noreferrer">
            {result.originalUrl}
          </a>
        </div>
        <div>
          <p className="label">Short Code</p>
          <p>{result.shortCode}</p>
        </div>
      </div>
    </section>
  )
}
