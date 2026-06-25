import { useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  const sessionExpired = searchParams.get('sessionExpired')

  const [form, setForm] = useState({ email: '', password: '' })
  const [fieldErrors, setFieldErrors] = useState({})
  const [formError, setFormError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  function handleChange(e) {
    setForm((prev) => ({ ...prev, [e.target.name]: e.target.value }))
  }

  async function handleSubmit(e) {
    e.preventDefault()
    setFormError('')
    setFieldErrors({})
    setSubmitting(true)
    try {
      await login(form)
      navigate('/dashboard', { replace: true })
    } catch (err) {
      if (err.validationErrors) setFieldErrors(err.validationErrors)
      setFormError(err.message || 'Login failed. Please check your credentials.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="auth-screen">
      <div className="auth-cover">
        <div className="brand">
          Ledger<span className="dot">.</span>
        </div>
        <div className="pitch">
          <h1>Every rupee, accounted for.</h1>
          <p>A calm, clear way to track what you spend - by day, by category, by month.</p>
          <div className="ledger-row-demo">
            <div className="demo-line">
              <span>Jun 20 · Groceries</span>
              <span>$475.00</span>
            </div>
            <div className="demo-line">
              <span>Jun 15 · Electricity</span>
              <span>$1,200.00</span>
            </div>
            <div className="demo-line">
              <span>Jun 09 · Train tickets</span>
              <span>$84.50</span>
            </div>
          </div>
        </div>
        <div className="foot">Your ledger, your data, always yours.</div>
      </div>

      <div className="auth-form-side">
        <div className="auth-form-card">
          <div className="eyebrow">Welcome back</div>
          <h2>Log in to your ledger</h2>
          <p className="subtitle">Pick up right where you left off.</p>

          {sessionExpired && (
            <div className="banner banner-error">Your session expired. Please log in again.</div>
          )}
          {formError && <div className="banner banner-error">{formError}</div>}

          <form onSubmit={handleSubmit} noValidate>
            <div className="field">
              <label htmlFor="email">Email</label>
              <input
                id="email"
                name="email"
                type="email"
                autoComplete="email"
                value={form.email}
                onChange={handleChange}
                className={fieldErrors.email ? 'has-error' : ''}
                required
              />
              {fieldErrors.email && <span className="error-text">{fieldErrors.email}</span>}
            </div>

            <div className="field">
              <label htmlFor="password">Password</label>
              <input
                id="password"
                name="password"
                type="password"
                autoComplete="current-password"
                value={form.password}
                onChange={handleChange}
                className={fieldErrors.password ? 'has-error' : ''}
                required
              />
              {fieldErrors.password && <span className="error-text">{fieldErrors.password}</span>}
            </div>

            <button type="submit" className="btn btn-primary btn-block" disabled={submitting}>
              {submitting ? 'Logging in…' : 'Log in'}
            </button>
          </form>

          <div className="switch-line">
            New here? <Link to="/register">Create an account</Link>
          </div>
        </div>
      </div>
    </div>
  )
}
