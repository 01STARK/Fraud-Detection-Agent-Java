import { useState } from 'react'
import TransactionForm from './components/TransactionForm'
import ResultCard from './components/ResultCard'
import AuditLogTable from './components/AuditLogTable'

function App() {
  const [result, setResult] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)
  const [activeTab, setActiveTab] = useState('analyze')

  const handleAnalyze = async (formData) => {
    setLoading(true)
    setError(null)
    setResult(null)
    try {
      const res = await fetch('/api/v1/transactions/analyze', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(formData)
      })
      if (!res.ok) {
        const text = await res.text()
        throw new Error(text || `HTTP ${res.status}`)
      }
      setResult(await res.json())
    } catch (e) {
      setError(e.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="app">
      <header className="header">
        <div className="header-inner">
          <div className="logo">
            <div className="logo-icon">⚡</div>
            <div>
              <div className="logo-title">AI Fraud Detection</div>
              <div className="logo-sub">Real-time transaction analysis</div>
            </div>
          </div>
          <div className="status-pill">
            <span className="status-dot" />
            System Online
          </div>
        </div>
      </header>

      <nav className="nav">
        <button className={`nav-btn${activeTab === 'analyze' ? ' active' : ''}`} onClick={() => setActiveTab('analyze')}>
          Analyze Transaction
        </button>
        <button className={`nav-btn${activeTab === 'logs' ? ' active' : ''}`} onClick={() => setActiveTab('logs')}>
          Audit Logs
        </button>
      </nav>

      <main className="main">
        {activeTab === 'analyze' && (
          <div className="analyze-layout">
            <TransactionForm onSubmit={handleAnalyze} loading={loading} />
            <div className="result-area">
              {error && <div className="error-card">⚠ {error}</div>}
              {!result && !error && !loading && (
                <div className="empty-state">
                  Submit a transaction to see the fraud analysis result
                </div>
              )}
              {loading && (
                <div className="empty-state">
                  <div className="spinner" />
                  Analyzing transaction...
                </div>
              )}
              {result && <ResultCard result={result} />}
            </div>
          </div>
        )}
        {activeTab === 'logs' && <AuditLogTable />}
      </main>
    </div>
  )
}

export default App
