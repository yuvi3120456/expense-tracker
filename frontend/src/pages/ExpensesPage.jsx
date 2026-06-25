import { useCallback, useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import Layout from '../components/Layout'
import Spinner from '../components/Spinner'
import CategoryBadge from '../components/CategoryBadge'
import { IconPlus, IconEdit, IconTrash, IconSearch } from '../components/Icons'
import { expenseService } from '../services/expenseService'
import { CATEGORIES } from '../utils/constants'
import { formatCurrency, formatDate } from '../utils/format'

export default function ExpensesPage() {
  const navigate = useNavigate()
  const [expenses, setExpenses] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [deletingId, setDeletingId] = useState(null)

  const [filters, setFilters] = useState({ keyword: '', category: '', startDate: '', endDate: '' })

  const loadExpenses = useCallback((activeFilters) => {
    setLoading(true)
    setError('')
    expenseService
      .list(activeFilters)
      .then(setExpenses)
      .catch((err) => setError(err.message || 'Could not load expenses.'))
      .finally(() => setLoading(false))
  }, [])

  useEffect(() => {
    loadExpenses(filters)
    // Intentionally only on mount - filter changes are applied explicitly via the form,
    // not on every keystroke, so the list doesn't refetch mid-typing.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  function handleFilterChange(e) {
    setFilters((prev) => ({ ...prev, [e.target.name]: e.target.value }))
  }

  function handleApplyFilters(e) {
    e.preventDefault()
    loadExpenses(filters)
  }

  function handleClearFilters() {
    const cleared = { keyword: '', category: '', startDate: '', endDate: '' }
    setFilters(cleared)
    loadExpenses(cleared)
  }

  async function handleDelete(expenseId) {
    if (!window.confirm('Delete this expense? This cannot be undone.')) return
    setDeletingId(expenseId)
    try {
      await expenseService.remove(expenseId)
      setExpenses((prev) => prev.filter((e) => e.id !== expenseId))
    } catch (err) {
      setError(err.message || 'Could not delete this expense.')
    } finally {
      setDeletingId(null)
    }
  }

  return (
    <Layout eyebrow="All entries" title="Expenses">
      <div className="toolbar">
        <form className="toolbar-filters" onSubmit={handleApplyFilters}>
          <input
            type="text"
            name="keyword"
            placeholder="Search description…"
            value={filters.keyword}
            onChange={handleFilterChange}
          />
          <select name="category" value={filters.category} onChange={handleFilterChange}>
            <option value="">All categories</option>
            {CATEGORIES.map((c) => (
              <option key={c.value} value={c.value}>
                {c.label}
              </option>
            ))}
          </select>
          <input type="date" name="startDate" value={filters.startDate} onChange={handleFilterChange} />
          <input type="date" name="endDate" value={filters.endDate} onChange={handleFilterChange} />
          <button type="submit" className="btn btn-secondary">
            <IconSearch style={{ width: 15, height: 15 }} />
            Apply
          </button>
          <button type="button" className="btn btn-secondary" onClick={handleClearFilters}>
            Clear
          </button>
        </form>
        <Link to="/expenses/new" className="btn btn-primary">
          <IconPlus style={{ width: 15, height: 15 }} />
          Add expense
        </Link>
      </div>

      {error && <div className="banner banner-error">{error}</div>}

      {loading && <Spinner center />}

      {!loading && expenses.length === 0 && (
        <div className="card empty-state">
          <h3>No expenses found</h3>
          <p>Try adjusting your filters, or log your first expense.</p>
          <Link to="/expenses/new" className="btn btn-primary">
            <IconPlus style={{ width: 15, height: 15 }} />
            Add expense
          </Link>
        </div>
      )}

      {!loading && expenses.length > 0 && (
        <div className="ledger-table">
          <div className="ledger-head">
            <div>Date</div>
            <div>Category</div>
            <div>Description</div>
            <div style={{ textAlign: 'right' }}>Amount</div>
            <div></div>
          </div>
          {expenses.map((exp) => (
            <div className="ledger-row" key={exp.id}>
              <div className="ledger-date">{formatDate(exp.expenseDate)}</div>
              <div>
                <CategoryBadge category={exp.category} />
              </div>
              <div className="ledger-desc" title={exp.description}>
                {exp.description || <span style={{ color: 'var(--color-ink-soft)' }}>—</span>}
              </div>
              <div className="ledger-amount">{formatCurrency(exp.amount)}</div>
              <div className="row-actions">
                <button
                  className="icon-btn"
                  aria-label="Edit expense"
                  onClick={() => navigate(`/expenses/${exp.id}/edit`)}
                >
                  <IconEdit />
                </button>
                <button
                  className="icon-btn danger"
                  aria-label="Delete expense"
                  disabled={deletingId === exp.id}
                  onClick={() => handleDelete(exp.id)}
                >
                  <IconTrash />
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </Layout>
  )
}
