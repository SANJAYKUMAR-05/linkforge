import { useRef, useState } from 'react'
import { createShortUrl, disableShortUrl, getUrlStats } from './api/urls'
import Header from './components/Header'
import Notification from './components/Notification'
import ResultCard from './components/ResultCard'
import AnalyticsPanel from './components/AnalyticsPanel'
import FeatureCard from './components/FeatureCard'
import { formatDateTime } from './utils/format'
import './App.css'

const features = [
  {
    title: 'Fast redirects',
    description: 'Backend redirects are built for speed with quick response handling.',
  },
  {
    title: 'Redis caching',
    description: 'Short URL lookups are cached for faster, more reliable traffic.',
  },
  {
    title: 'Expiring links',
    description: 'Create temporary links that expire automatically when needed.',
  },
  {
    title: 'Click analytics',
    description: 'View real click counts from Redis-backed analytics.',
  },
  {
    title: 'Rate limiting',
    description: 'Protect link creation with backend rate limiting for fair use.',
  },
  {
    title: 'Disable links',
    description: 'Turn off a short URL instantly when you want to stop traffic.',
  },
]

/*
 * Returns the current LOCAL datetime in the format required by
 * <input type="datetime-local">.
 *
 * Example:
 * 2026-08-03T00:15
 *
 * We intentionally compensate for the timezone offset before calling
 * toISOString() because datetime-local expects a timezone-free local value.
 *
 * IMPORTANT:
 * This helper is ONLY used for the input's "min" attribute.
 * API expiration values are NOT converted using toISOString().
 */
const getCurrentLocalDateTime = () => {
  const now = new Date()

  const localTime = new Date(
    now.getTime() - now.getTimezoneOffset() * 60 * 1000,
  )

  return localTime.toISOString().slice(0, 16)
}

/*
 * Convert the value produced by datetime-local into the format expected
 * by Spring Boot LocalDateTime.
 *
 * Browser:
 * 2026-08-03T00:15
 *
 * Backend:
 * 2026-08-03T00:15:00
 *
 * NO UTC conversion is performed here.
 */
const formatExpirationForApi = (value) => {
  if (!value) {
    return null
  }

  // datetime-local normally gives YYYY-MM-DDTHH:mm
  if (value.length === 16) {
    return `${value}:00`
  }

  return value
}

function App() {
  const [url, setUrl] = useState('')
  const [expiresAt, setExpiresAt] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [shortLink, setShortLink] = useState(null)
  const [stats, setStats] = useState(null)
  const [statsLoading, setStatsLoading] = useState(false)
  const [statsError, setStatsError] = useState('')
  const [copied, setCopied] = useState(false)
  const [notification, setNotification] = useState(null)
  const [confirmDisable, setConfirmDisable] = useState(false)
  const [disableLoading, setDisableLoading] = useState(false)
  const [touched, setTouched] = useState(false)

  const notificationTimer = useRef(null)

  const urlValue = url.trim()

  /*
   * URL validation
   */
  const urlError = touched
    ? urlValue.length === 0
      ? 'Please enter a destination URL.'
      : !/^https?:\/\/.+/.test(urlValue)
        ? 'URL must begin with http:// or https://.'
        : ''
    : ''

  /*
   * Expiration validation
   *
   * new Date(expiresAt) is used ONLY for comparing the selected local
   * datetime with the user's current local time.
   *
   * It is NOT used when sending the value to the backend.
   */
  const expirationError =
    expiresAt && new Date(expiresAt).getTime() <= Date.now()
      ? 'Expiration time must be in the future.'
      : ''

  const showNotification = (type, message) => {
    setNotification({
      type,
      message,
    })

    if (notificationTimer.current) {
      window.clearTimeout(notificationTimer.current)
    }

    notificationTimer.current = window.setTimeout(() => {
      setNotification(null)
    }, 4200)
  }

  const clearNotification = () => {
    setNotification(null)

    if (notificationTimer.current) {
      window.clearTimeout(notificationTimer.current)
    }
  }

  const normalizeApiErrorMessage = (err) => {
    if (err?.message) {
      return err.message
    }

    const fallback =
      'Unable to connect to the LinkForge server. Please try again later.'

    const lower = String(err?.toString() || '').toLowerCase()

    if (lower.includes('fetch') || lower.includes('network')) {
      return fallback
    }

    return fallback
  }

  /*
   * Format backend analytics values for UI display.
   */
  const formatStats = (payload) => ({
    ...payload,

    createdAt: payload.createdAt
      ? formatDateTime(payload.createdAt)
      : '—',

    expiresAt: payload.expiresAt
      ? formatDateTime(payload.expiresAt)
      : 'No expiration',
  })

  /*
   * Fetch analytics from:
   *
   * GET /api/v1/urls/{shortCode}/stats
   */
  const handleFetchStats = async (shortCode) => {
    setStatsError('')
    setStatsLoading(true)

    try {
      const latestStats = await getUrlStats(shortCode)

      setStats(formatStats(latestStats))

      return latestStats
    } catch (err) {
      setStatsError(normalizeApiErrorMessage(err))
      throw err
    } finally {
      setStatsLoading(false)
    }
  }

  /*
   * Create short URL
   *
   * POST /api/v1/urls
   */
  const handleSubmit = async (event) => {
    event.preventDefault()

    setTouched(true)
    setError('')
    setStats(null)
    setStatsError('')
    setConfirmDisable(false)
    setCopied(false)

    /*
     * Stop submission when either field is invalid.
     */
    if (urlError || expirationError) {
      return
    }

    setLoading(true)

    try {
      /*
       * IMPORTANT:
       *
       * Do NOT do:
       *
       * new Date(expiresAt).toISOString()
       *
       * datetime-local already represents the local datetime selected
       * by the user.
       *
       * Spring Boot uses LocalDateTime, so we send:
       *
       * 2026-08-03T00:15:00
       *
       * instead of converting it to UTC.
       */
      const payload = {
        url: urlValue,
        expiresAt: formatExpirationForApi(expiresAt),
      }

      const response = await createShortUrl(payload)

      setShortLink(response)

      showNotification(
        'success',
        'Short link created successfully.',
      )

      /*
       * Clear creation form after successful creation.
       */
      setUrl('')
      setExpiresAt('')
      setTouched(false)

      /*
       * Immediately fetch analytics for the newly-created link.
       */
      try {
        await handleFetchStats(response.shortCode)
      } catch {
        /*
         * Analytics errors are displayed separately.
         * The created short link remains visible.
         */
      }
    } catch (err) {
      if (err?.status === 429) {
        setError(
          'Rate limit exceeded. Please wait a moment and try again.',
        )
      } else if (err?.status === 400) {
        setError(normalizeApiErrorMessage(err))
      } else {
        setError(normalizeApiErrorMessage(err))
      }
    } finally {
      setLoading(false)
    }
  }

  /*
   * Copy generated short URL.
   */
  const handleCopy = async () => {
    if (!shortLink?.shortUrl) {
      return
    }

    try {
      await navigator.clipboard.writeText(shortLink.shortUrl)

      setCopied(true)

      showNotification(
        'success',
        'Short URL copied to clipboard.',
      )

      window.setTimeout(() => {
        setCopied(false)
      }, 1600)
    } catch {
      setError(
        'Copy failed. Please copy the link manually.',
      )
    }
  }

  /*
   * Open short URL.
   *
   * This will hit:
   *
   * GET /{shortCode}
   *
   * which also increments Redis-backed analytics.
   */
  const handleOpen = () => {
    if (shortLink?.shortUrl) {
      window.open(
        shortLink.shortUrl,
        '_blank',
        'noopener',
      )
    }
  }

  /*
   * Refresh Redis-backed analytics.
   */
  const handleRefresh = async () => {
    if (!shortLink?.shortCode) {
      return
    }

    try {
      await handleFetchStats(shortLink.shortCode)

      showNotification(
        'success',
        'Analytics updated.',
      )
    } catch {
      /*
       * Error already handled by handleFetchStats.
       */
    }
  }

  /*
   * Disable generated short URL.
   *
   * First click asks for confirmation.
   * Second confirmed click performs the request.
   */
  const handleDisable = async () => {
    if (!shortLink?.shortCode) {
      return
    }

    if (!confirmDisable) {
      setConfirmDisable(true)
      return
    }

    setDisableLoading(true)
    setStatsError('')

    try {
      await disableShortUrl(shortLink.shortCode)

      setConfirmDisable(false)

      /*
       * Refresh stats so the UI immediately reflects:
       *
       * disabled: true
       */
      await handleFetchStats(shortLink.shortCode)

      showNotification(
        'success',
        'Link disabled successfully.',
      )
    } catch (err) {
      setStatsError(
        normalizeApiErrorMessage(err),
      )
    } finally {
      setDisableLoading(false)
    }
  }

  const isLinkDisabled = stats?.disabled ?? false

  return (
    <div className="app-shell">
      <Header />

      <main>
        <section className="hero-panel">
          <div className="hero-copy">
            <p className="eyebrow">
              LinkForge
            </p>

            <h1>
              Short links with expiration, analytics, and control.
            </h1>

            <p className="hero-description">
              Create reusable short URLs, open them instantly,
              and refresh analytics to see Redis-backed click
              counts.
            </p>
          </div>

          <div
            className="hero-card"
            id="shorten"
          >
            <div className="hero-card-header">
              <p className="section-label">
                Create a short link
              </p>

              <h2>
                Start with a destination URL
              </h2>
            </div>

            <form
              className="shorten-form"
              onSubmit={handleSubmit}
              noValidate
            >
              <label htmlFor="destination-url">
                Destination URL
              </label>

              <input
                id="destination-url"
                type="url"
                value={url}
                onChange={(event) => {
                  setUrl(event.target.value)
                }}
                placeholder="https://example.com/page"
                aria-invalid={!!urlError}
                aria-describedby={
                  urlError
                    ? 'url-error'
                    : undefined
                }
                disabled={loading}
                required
              />

              {urlError ? (
                <p
                  className="field-error"
                  id="url-error"
                >
                  {urlError}
                </p>
              ) : null}

              <label htmlFor="expires-at">
                Expiration (optional)
              </label>

              <input
                id="expires-at"
                type="datetime-local"
                value={expiresAt}
                min={getCurrentLocalDateTime()}
                onChange={(event) => {
                  setExpiresAt(event.target.value)
                }}
                aria-invalid={!!expirationError}
                aria-describedby={
                  expirationError
                    ? 'expiration-error'
                    : undefined
                }
                disabled={loading}
              />

              {expirationError ? (
                <p
                  className="field-error"
                  id="expiration-error"
                >
                  {expirationError}
                </p>
              ) : null}

              <button
                type="submit"
                className="primary"
                disabled={
                  loading ||
                  !!urlError ||
                  !!expirationError
                }
              >
                {loading
                  ? 'Creating...'
                  : 'Shorten URL'}
              </button>

              {error ? (
                <div
                  className="submit-error"
                  role="alert"
                >
                  {error}
                </div>
              ) : null}
            </form>
          </div>
        </section>

        {notification ? (
          <Notification
            type={notification.type}
            message={notification.message}
            onClose={clearNotification}
          />
        ) : null}

        <section
          className="results-section"
          id="results"
        >
          {shortLink ? (
            <>
              <ResultCard
                result={shortLink}
                onCopy={handleCopy}
                onOpen={handleOpen}
                copyLabel={
                  copied
                    ? 'Copied!'
                    : 'Copy'
                }
                disabled={isLinkDisabled}
              />

              <AnalyticsPanel
                stats={stats}
                loading={statsLoading}
                error={statsError}
                onRefresh={handleRefresh}
                onDisable={handleDisable}
                disabled={isLinkDisabled}
                disableLoading={disableLoading}
                confirmDisable={confirmDisable}
                onToggleConfirm={handleDisable}
                onCancelConfirm={() =>
                  setConfirmDisable(false)
                }
              />
            </>
          ) : (
            <div className="placeholder-card">
              <h2>
                Ready to forge a short link?
              </h2>

              <p>
                Submit a destination URL above and the
                backend will return a short link with
                analytics.
              </p>
            </div>
          )}
        </section>

        <section
          className="feature-grid"
          id="features"
        >
          {features.map((feature) => (
            <FeatureCard
              key={feature.title}
              title={feature.title}
              description={feature.description}
            />
          ))}
        </section>
      </main>
    </div>
  )
}

export default App