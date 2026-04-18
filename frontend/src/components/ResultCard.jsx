function scoreColor(score) {
  if (score >= 0.7) return 'var(--red)'
  if (score >= 0.5) return 'var(--orange)'
  if (score >= 0.3) return 'var(--yellow)'
  return 'var(--green)'
}

function formatFeatureName(key) {
  return key.replace(/_/g, ' ').replace(/\b\w/g, (c) => c.toUpperCase())
}

export default function ResultCard({ result }) {
  const score = result.anomalyScore
  const pct = Math.round(score * 100)
  const maxFeature = Math.max(...Object.values(result.featureContributions))

  return (
    <div className="card">
      <div className="result-header">
        <div className="result-txn">
          Transaction <span>{result.txnId}</span>
          <div style={{ marginTop: 4, fontSize: '0.75rem' }}>
            {new Date(result.analyzedAt).toLocaleString()}
          </div>
        </div>
        <div className="badges">
          <span className={`badge badge-${result.riskLevel}`}>{result.riskLevel} Risk</span>
          <span className={`badge badge-${result.decision}`}>{result.decision.replace(/_/g, ' ')}</span>
        </div>
      </div>

      <div className="score-section">
        <div className="score-label">
          <span>Anomaly Score</span>
          <span style={{ color: scoreColor(score) }}>{pct}%</span>
        </div>
        <div className="score-bar-bg">
          <div className="score-bar-fill" style={{ width: `${pct}%`, background: scoreColor(score) }} />
        </div>
      </div>

      <div className="card-title">AI Explanation</div>
      <div className="explanation">{result.explanation}</div>

      <div className="card-title">Feature Contributions</div>
      <div className="features-grid">
        {Object.entries(result.featureContributions).map(([key, val]) => (
          <div className="feature-row" key={key}>
            <div className="feature-name">{formatFeatureName(key)}</div>
            <div className="feature-bar-bg">
              <div className="feature-bar-fill" style={{ width: maxFeature > 0 ? `${(val / maxFeature) * 100}%` : '0%' }} />
            </div>
            <div className="feature-val">{val.toLocaleString(undefined, { maximumFractionDigits: 2 })}</div>
          </div>
        ))}
      </div>
    </div>
  )
}
