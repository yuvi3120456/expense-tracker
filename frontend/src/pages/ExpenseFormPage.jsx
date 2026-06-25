import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import Layout from '../components/Layout'
import Spinner from '../components/Spinner'
import { expenseService } from '../services/expenseService'
import { CATEGORIES } from '../utils/constants'
import { todayIso } from '../utils/format'

const EMPTY_FORM = { amount: '', category: '', description: '', expenseDate: todayIso() }

export default function ExpenseFormPage() {
  const { expenseId } = useParams()
  const isEditMode = Boolean(expenseId)
  const navigate = useNavigate()

  const [form, setForm] = useState(EMPTY_FORM)
  const [loading, setLoading] = useState(isEditMode)
  const [submitting, setSubmitting] = useState(false)
  const [fieldErrors, setFieldErrors] = useState({})
  const [formError, setFormError] = useState('')

  useEffect(() => {
    if (!isEditMode) return
    let isMounted = true
    expenseService
      .getById(expenseId)
      .then((exp) => {
        if (isMounted) {
          setForm({
            amount: String(exp.amount),
            category: exp.category,
            description: exp.description || '',
            expenseDate: exp.expenseDate,
          })
        }
      })
      .catch((err) => {
        if (isMounted) setFormError(err.message || 'Could not load this expense.')
      })
      .finally(() => {
        if (isMounted) setLoading(false)
      })
    return () => {
      isMounted = false
    }
  }, [expenseId, isEditMode])

  function handleChange(e) {
    setForm((prev) => ({ ...prev, [e.target.name]: e.target.value }))
  }

  async function handleSubmit(e) {
    e.preventDefault()
    setFormError('')
    setFieldErrors({})
    setSubmitting(true)

    const payload = {
      amount: parseFloat(form.amount),
      category: form.category,
      description: form.description,
      expenseDate: form.expenseDate,
    }

    try {
      if (isEditMode) {
        await expenseService.update(expenseId, payload)
      } else {
        await expenseService.create(payload)
      }
      navigate('/expenses')
    } catch (err) {
      if (err.validationErrors) setFieldErrors(err.validationErrors)
      setFormError(err.message || 'Could not save this expense. Please check the fields below.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <Layout eyebrow={isEditMode ? 'Update entry' : 'New entry'} title={isEditMode ? 'Edit expense' : 'Add expense'}>
      {loading ? (
        <Spinner center />
      ) : (
        <div className="card form-page-card">
          {formError && <div className="banner banner-error">{formError}</div>}

          <form onSubmit={handleSubmit} noValidate>
            <div className="field-row">
              <div className="field">
                <label htmlFor="amount">Amount</label>
                <input
                  id="amount"
                  name="amount"
                  type="number"
                  step="0.01"
                  min="0.01"
                  value={form.amount}
                  onChange={handleChange}
                  className={fieldErrors.amount ? 'has-error' : ''}
                  required
                />
                {fieldErrors.amount && <span className="error-text">{fieldErrors.amount}</span>}
              </div>

              <div className="field">
                <label htmlFor="category">Category</label>
                <select
                  id="category"
                  name="category"
                  value={form.category}
                  onChange={handleChange}
                  className={fieldErrors.category ? 'has-error' : ''}
                  required
                >
                  <option value="" disabled>
                    Select a category
                  </option>
                  {CATEGORIES.map((c) => (
                    <option key={c.value} value={c.value}>
                      {c.label}
                    </option>
                  ))}
                </select>
                {fieldErrors.category && <span className="error-text">{fieldErrors.category}</span>}
              </div>
            </div>

            <div className="field">
              <label htmlFor="expenseDate">Date</label>
              <input
                id="expenseDate"
                name="expenseDate"
                type="date"
                max={todayIso()}
                value={form.expenseDate}
                onChange={handleChange}
                className={fieldErrors.expenseDate ? 'has-error' : ''}
                required
              />
              {fieldErrors.expenseDate && <span className="error-text">{fieldErrors.expenseDate}</span>}
            </div>

            <div className="field">
              <label htmlFor="description">Description</label>
              <input
                id="description"
                name="description"
                type="text"
                placeholder="e.g. Weekly groceries"
                value={form.description}
                onChange={handleChange}
                className={fieldErrors.description ? 'has-error' : ''}
              />
              {fieldErrors.description && <span className="error-text">{fieldErrors.description}</span>}
            </div>

            <div className="form-actions">
              <button type="submit" className="btn btn-primary" disabled={submitting}>
                {submitting ? 'Saving…' : isEditMode ? 'Save changes' : 'Add expense'}
              </button>
              <button type="button" className="btn btn-secondary" onClick={() => navigate('/expenses')}>
                Cancel
              </button>
            </div>
          </form>
        </div>
      )}
    </Layout>
  )
}
