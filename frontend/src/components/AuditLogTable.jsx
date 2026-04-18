import { useState, useEffect } from 'react'

const FILTERS = ['ALL', 'BLOCK', 'FLAG_FOR_REVIEW', 'MONITOR', 'APPROVE']

export default function AuditLogTable() {
  const [logs, setLogs] = useState([])
  const [filter, setFilter] = useState('ALL')
  const [loading, setLoading] = useState(false)

  const fetchLogs = async (decision) => {
    setLoading(true)
    try {
      const url = decision === 'ALL'
        ? '/api/v1/transactions/audit-logs'
        : `/api/v1/transactions/audit-logs/decision/${decision}`
      const res = await fetch(url)
      if (!res.ok) throw new Error(`HTTP ${res.status}`)
      setLogs(await res.json())
    } catch {
      setLogs([])
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { fetchLogs(filter) }, [filter])

  const decisionColor = (d) => ({
    BLOCK: 'var(--red)',
    FLAG_FOR_REVIEW: 'var(--orange)',
    MONITOR: 'var(--yellow)',
    APPROVE: 'var(--green)',
  }[d] || 'var(--muted)')

  return (
    <div className="card">
      <div className="audit-header">
        <div className="card-title" style={{ margin: 0 }}>Audit Logs</div>
        <div style={{ display: 'flex', gap: '8px', alignItems: 'center', flexWrap: 'wrap' }}>
          <div className="filter-tabs">
            {FILTERS.map((f) => (
              <button key={f} className={`filter-tab${filter === f ? ' active' : ''}`} onClick={() => setFilter(f)}>
                {f.replace(/_/g, ' ')}
              </button>
            ))}
          </div>
          <button className="refresh-btn" onClick={() => fetchLogs(filter)}>↻ Refresh</button>
        </div>
      </div>

      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Transaction ID</th>
              <th>Sender</th>
              <th>Receiver</th>
              <th>Amount</th>
              <th>Country</th>
              <th>Score</th>
              <th>Risk</th>
              <th>Decision</th>
              <th>Time</th>
            </tr>
          </thead>
          <tbody>
            {loading && (
              <tr className="loading-row"><td colSpan={9}>Loading...</td></tr>
            )}
            {!loading && logs.length === 0 && (
              <tr><td colSpan={9} className="table-empty">No records found</td></tr>
            )}
            {!loading && logs.map((log) => (
              <tr key={log.id}>
                <td className="mono">{log.txnId}</td>
                <td>{log.sender}</td>
                <td>{log.receiver}</td>
                <td className="amount-cell">${log.amount.toLocaleString()}</td>
                <td>{log.country}</td>
                <td>{Math.round(log.anomalyScore * 100)}%</td>
                <td><span className={`badge badge-${log.riskLevel}`}>{log.riskLevel}</span></td>
                <td>
                  <span style={{ color: decisionColor(log.decision), fontSize: '0.82rem', fontWeight: 600 }}>
                    {log.decision.replace(/_/g, ' ')}
                  </span>
                </td>
                <td className="mono">{new Date(log.createdAt).toLocaleString()}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
