import { useState } from 'react'

const CATEGORIES = ['transfer', 'payment', 'withdrawal', 'deposit', 'purchase', 'refund']
const COUNTRIES = ['US', 'UK', 'CA', 'AU', 'DE', 'FR', 'IN', 'JP', 'CN', 'BR']

function generateTxnId() {
  return 'TXN-' + Math.random().toString(36).substring(2, 10).toUpperCase()
}

export default function TransactionForm({ onSubmit, loading }) {
  const [form, setForm] = useState({
    txnId: generateTxnId(),
    sender: '',
    receiver: '',
    amount: '',
    country: 'US',
    category: 'transfer',
  })

  const set = (k) => (e) => setForm((f) => ({ ...f, [k]: e.target.value }))

  const handleSubmit = (e) => {
    e.preventDefault()
    onSubmit({ ...form, amount: parseFloat(form.amount) })
  }

  const randomize = () => {
    const amounts = [150, 950, 4200, 9500, 9800, 250, 12000, 75]
    const names = ['alice', 'bob', 'charlie', 'diana', 'eve', 'frank', 'grace']
    setForm({
      txnId: generateTxnId(),
      sender: names[Math.floor(Math.random() * names.length)],
      receiver: names[Math.floor(Math.random() * names.length)],
      amount: amounts[Math.floor(Math.random() * amounts.length)],
      country: COUNTRIES[Math.floor(Math.random() * COUNTRIES.length)],
      category: CATEGORIES[Math.floor(Math.random() * CATEGORIES.length)],
    })
  }

  return (
    <div className="card">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.25rem' }}>
        <div className="card-title" style={{ margin: 0 }}>Transaction Details</div>
        <button type="button" onClick={randomize} style={{ background: 'none', border: '1px solid var(--border)', color: 'var(--muted)', borderRadius: '6px', padding: '4px 10px', cursor: 'pointer', fontSize: '0.78rem' }}>
          Random
        </button>
      </div>
      <form className="form" onSubmit={handleSubmit}>
        <div className="field">
          <label>Transaction ID</label>
          <input value={form.txnId} onChange={set('txnId')} required placeholder="TXN-XXXXXXXX" />
        </div>
        <div className="form-row">
          <div className="field">
            <label>Sender</label>
            <input value={form.sender} onChange={set('sender')} required placeholder="account-id" />
          </div>
          <div className="field">
            <label>Receiver</label>
            <input value={form.receiver} onChange={set('receiver')} required placeholder="account-id" />
          </div>
        </div>
        <div className="form-row">
          <div className="field">
            <label>Amount (USD)</label>
            <input type="number" min="0.01" step="0.01" value={form.amount} onChange={set('amount')} required placeholder="0.00" />
          </div>
          <div className="field">
            <label>Country</label>
            <select value={form.country} onChange={set('country')}>
              {COUNTRIES.map((c) => <option key={c}>{c}</option>)}
            </select>
          </div>
        </div>
        <div className="field">
          <label>Category</label>
          <select value={form.category} onChange={set('category')}>
            {CATEGORIES.map((c) => <option key={c}>{c}</option>)}
          </select>
        </div>
        <button type="submit" className="submit-btn" disabled={loading}>
          {loading ? 'Analyzing...' : 'Analyze Transaction'}
        </button>
      </form>
    </div>
  )
}
