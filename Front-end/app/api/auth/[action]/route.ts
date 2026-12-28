import { NextRequest, NextResponse } from 'next/server'

const allowedActions = new Set(['request-nonce', 'verify', 'refresh'])

type BackendAuthResponse = {
  token?: string
  refreshToken?: string
  walletAddress?: string
  role?: string
  message?: string
  expiresIn?: number // seconds
}

function getBackendUrl() {
  return (process.env.AIMARKETPLACE_API_URL ?? 'http://localhost:8000').replace(/\/$/, '')
}

export async function POST(
  request: NextRequest,
  { params }: { params: Promise<{ action: string }> },
) {
  const { action } = await params

  if (!allowedActions.has(action)) {
    return NextResponse.json({ message: 'Unknown auth action' }, { status: 404 })
  }

  const backendUrl = getBackendUrl()

  let body: unknown
  try {
    body = await request.json()
  } catch {
    return NextResponse.json({ message: 'Request body must be valid JSON.' }, { status: 400 })
  }

  let backendResponse: Response
  try {
    backendResponse = await fetch(`${backendUrl}/api/auth/${action}`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
      body: JSON.stringify(body),
      cache: 'no-store',
    })
  } catch {
    return NextResponse.json(
      { message: 'Unable to reach the authentication service. Is the backend running on port 8000?' },
      { status: 502 },
    )
  }

  let data: BackendAuthResponse
  try {
    data = (await backendResponse.json()) as BackendAuthResponse
  } catch {
    return NextResponse.json(
      { message: 'The authentication service returned an invalid response.' },
      { status: 502 },
    )
  }

  // Tokens stay in HttpOnly cookies, never in the JSON sent to the browser
  const { token, refreshToken, ...safe } = data
  const outgoing = NextResponse.json(safe, { status: backendResponse.status })

  if (backendResponse.ok && token && refreshToken && data.walletAddress) {
    const secure = process.env.NODE_ENV === 'production'
    const expiresInSeconds = data.expiresIn ?? 86400

    const base = { sameSite: 'lax' as const, secure, path: '/' }

    outgoing.cookies.set('aimarketplace_token', token, {
      ...base,
      httpOnly: true,
      maxAge: expiresInSeconds,
    })
    outgoing.cookies.set('aimarketplace_refresh_token', refreshToken, {
      ...base,
      httpOnly: true,
      maxAge: 60 * 60 * 24 * 7, // backend refresh token default: 7 days
    })
    outgoing.cookies.set('aimarketplace_wallet', data.walletAddress, {
      ...base,
      httpOnly: true,
      maxAge: expiresInSeconds,
    })
    // Readable in the browser so the UI can show the address
    outgoing.cookies.set('aimarketplace_wallet_pub', data.walletAddress, {
      ...base,
      httpOnly: false,
      maxAge: expiresInSeconds,
    })
  }

  return outgoing
}