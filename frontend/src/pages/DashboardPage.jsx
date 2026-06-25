import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import Layout from '../components/Layout'
import Spinner from '../components/Spinner'
import { expenseService } from '../services/expenseService'
import { formatCurrency, formatDate } from '../utils/format'
import { categoryMeta } from '../utils/constants'

export default function DashboardPage() {
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let isMounted = true
    setLoading(true)
    expenseService
      .dashboard()
      .then((res) => {
        if (isMounted) setData(res)
      })
      .catch((err) => {
        if (isMounted) setError(err.message || 'Could not load the dashboard.')
      })
      .finally(() => {
        if (isMounted) setLoading(false)
      })
    return () => {
      isMounted = false
    }
  }, [])

  const monthLabel = new Date().toLocaleDateString('en-US', { month: 'long', year: 'numeric' })

  return (
    <Layout eyebrow="Overview" title="Dashboard">
      {loading && <Spinner center />}
      {!loading && error && <div className="banner banner-error">{error}</div>}

      {!loading && !error && data && (
        <>
          <div className="stat-grid">
            <div className="card stat-card accent">
              <div className="stat-label">Total spent (all time)</div>
              <div className="stat-value mono">{formatCurrency(data.totalAmountAllTime)}</div>
              <div className="stat-sub">{data.totalExpenseCount} expense{data.totalExpenseCount === 1 ? '' : 's'} logged</div>
            </div>
            <div className="card stat-card">
              <div className="stat-label">This month</div>
              <div className="stat-value mono">{formatCurrency(data.currentMonthTotal)}</div>
              <div className="stat-sub">{monthLabel}</div>
            </div>
            <div className="card stat-card">
              <div className="stat-label">Top category</div>
              <div className="stat-value">
                {data.categoryBreakdown?.length
                  ? categoryMeta(
                      [...data.categoryBreakdown].sort((a, b) => b.totalAmount - a.totalAmount)[0].category
                    ).label
                  : '—'}
              </div>
              <div className="stat-sub">By total spend</div>
            </div>
          </div>

          <div className="panel-grid">
            <div className="card panel">
              <h3>Spending by category</h3>
              {(!data.categoryBreakdown || data.categoryBreakdown.length === 0) && (
                <p className="panel-empty">No expenses yet - add one to see your breakdown.</p>
              )}
              {data.categoryBreakdown && data.categoryBreakdown.length > 0 && (
                <CategoryBars breakdown={data.categoryBreakdown} />
              )}
            </div>

            <div className="card panel">
              <h3>Recent expenses</h3>
              {(!data.recentExpenses || data.recentExpenses.length === 0) && (
                <p className="panel-empty">Nothing logged yet.</p>
              )}
              {data.recentExpenses && data.recentExpenses.length > 0 && (
                <ul className="recent-list">
                  {data.recentExpenses.map((exp) => (
                    <li key={exp.id} className="recent-item">
                      <div>
                        <div className="recent-desc">{exp.description || categoryMeta(exp.category).label}</div>
                        <div className="recent-date">{formatDate(exp.expenseDate)}</div>
                      </div>
                      <div className="recent-amount">{formatCurrency(exp.amount)}</div>
                    </li>
                  ))}
                </ul>
              )}
              <div style={{ marginTop: 16 }}>
                <Link to="/expenses" className="btn btn-secondary" style={{ fontSize: 13 }}>
                  View all expenses
                </Link>
              </div>
            </div>
          </div>
        </>
      )}
    </Layout>
  )
}

function CategoryBars({ breakdown }) {
  const max = Math.max(...breakdown.map((b) => b.totalAmount), 1)
  const sorted = [...breakdown].sort((a, b) => b.totalAmount - a.totalAmount)

  return (
    <div>
      {sorted.map((row) => {
        const meta = categoryMeta(row.category)
        const pct = Math.max((row.totalAmount / max) * 100, 3)
        return (
          <div className="cat-bar-row" key={row.category}>
            <div className="cat-name">
              <span className="cat-dot" style={{ background: meta.color }} />
              {meta.label}
            </div>
            <div className="cat-bar-track">
              <div className="cat-bar-fill" style={{ width: `${pct}%`, background: meta.color }} />
            </div>
            <div className="cat-amount">{formatCurrency(row.totalAmount)}</div>
          </div>
        )
      })}
    </div>
  )
}
