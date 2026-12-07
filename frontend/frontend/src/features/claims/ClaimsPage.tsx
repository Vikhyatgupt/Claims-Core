import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../../hooks/useAuth'
import { listClaims } from '../../services/claimService'
import type { ClaimListResponse } from '../../types/claim'

export function ClaimsPage() {
  const { session, logout } = useAuth()
  const navigate = useNavigate()
  const [data, setData] = useState<ClaimListResponse | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    let cancelled = false
    listClaims()
      .then((result) => {
        if (!cancelled) setData(result)
      })
      .catch(() => {
        if (!cancelled) setError('Could not load claims.')
      })
    return () => {
      cancelled = true
    }
  }, [])

  function handleLogout() {
    logout()
    navigate('/login', { replace: true })
  }

  const companyName = data?.companyName ?? session?.companyName ?? ''

  return (
    <div className="shell">
      <header className="topbar">
        <div>
          <strong>ClaimFlow</strong>
          <span className="muted"> · {companyName}</span>
        </div>
        <div className="topbar-right">
          <span className="muted">
            {session?.fullName} ({session?.role})
          </span>
          <button type="button" className="secondary" onClick={handleLogout}>
            Logout
          </button>
        </div>
      </header>

      <main className="content">
        <h1>Claims</h1>

        {error && (
          <p className="error" role="alert">
            {error}
          </p>
        )}
        {!error && !data && <p className="muted">Loading…</p>}

        {data && data.items.length === 0 && (
          <div className="card empty" data-testid="empty-claims">
            <p>No claims yet for {data.companyName}.</p>
          </div>
        )}

        {data && data.items.length > 0 && (
          <table className="card">
            <thead>
              <tr>
                <th>Claim number</th>
                <th>Stage</th>
                <th>Registered</th>
              </tr>
            </thead>
            <tbody>
              {data.items.map((claim) => (
                <tr key={claim.id}>
                  <td>{claim.claimNumber}</td>
                  <td>{claim.stage}</td>
                  <td>{new Date(claim.createdAt).toLocaleString()}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </main>
    </div>
  )
}