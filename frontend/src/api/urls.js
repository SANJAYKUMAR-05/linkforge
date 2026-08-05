const BACKEND_URL = import.meta.env.VITE_API_BASE_URL || ''
const API_BASE = `${BACKEND_URL}/api/v1/urls`

async function parseResponse(response) {
  const contentType = response.headers.get('content-type') || ''
  const hasJson = contentType.includes('application/json')
  const body = hasJson ? await response.json().catch(() => null) : null

  if (!response.ok) {
    const message = body?.message ||
      (response.status >= 500
        ? 'Server error. Please try again later.'
        : 'Unable to complete the request.')
    const error = new Error(message)
    error.status = response.status
    error.error = body?.error
    throw error
  }

  return body
}

export async function createShortUrl({ url, expiresAt }) {
  const response = await fetch(API_BASE, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ url, expiresAt }),
  })

  return parseResponse(response)
}

export async function getUrlStats(shortCode) {
  const response = await fetch(`${API_BASE}/${encodeURIComponent(shortCode)}/stats`, {
    method: 'GET',
  })

  return parseResponse(response)
}

export async function disableShortUrl(shortCode) {
  const response = await fetch(`${API_BASE}/${encodeURIComponent(shortCode)}/disable`, {
    method: 'PATCH',
  })

  if (response.status === 204) {
    return null
  }

  return parseResponse(response)
}
