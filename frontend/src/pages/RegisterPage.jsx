import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function RegisterPage() {
  const { register } = useAuth()
  const navigate = useNavigate()

  const [form, setForm] = useState({ fullName: '', email: '', password: '' })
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
      await register(form)
      navigate('/dashboard', { replace: true })
    } catch (err) {
      if (err.validationErrors) setFieldErrors(err.validationErrors)
      setFormError(err.message || 'Registration failed. Please try again.')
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
          <h1>Start your ledger today.</h1>
          <p>Set up takes under a minute. No spreadsheets, no friction - just a clear record of your spending.</p>
          <div className="ledger-row-demo">
            <div className="demo-line">
              <span>Categories</span>
              <span>8 built in</span>
            </div>
            <div className="demo-line">
              <span>Monthly summaries</span>
              <span>Automatic</span>
            </div>
            <div className="demo-line">
              <span>Your data</span>
              <span>Private to you</span>
            </div>
          </div>
        </div>
        <div className="foot">Your ledger, your data, always yours.</div>
      </div>

      <div className="auth-form-side">
        <div className="auth-form-card">
          <div className="eyebrow">Get started</div>
          <h2>Create your account</h2>
          <p className="subtitle">A few details and you're in.</p>

          {formError && <div className="banner banner-error">{formError}</div>}

          <form onSubmit={handleSubmit} noValidate>
            <div className="field">
              <label htmlFor="fullName">Full name</label>
              <input
                id="fullName"
                name="fullName"
                type="text"
                autoComplete="name"
                value={form.fullName}
                onChange={handleChange}
                className={fieldErrors.fullName ? 'has-error' : ''}
                required
              />
              {fieldErrors.fullName && <span className="error-text">{fieldErrors.fullName}</span>}
            </div>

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
                autoComplete="new-password"
                value={form.password}
                onChange={handleChange}
                className={fieldErrors.password ? 'has-error' : ''}
                required
              />
              {fieldErrors.password ? (
                <span className="error-text">{fieldErrors.password}</span>
              ) : (
                <span className="error-text" style={{ color: 'var(--color-ink-soft)' }}>
                  At least 8 characters, with one letter and one number.
                </span>
              )}
            </div>

            <button type="submit" className="btn btn-primary btn-block" disabled={submitting}>
              {submitting ? 'Creating account…' : 'Create account'}
            </button>
          </form>

          <div className="switch-line">
            Already have an account? <Link to="/login">Log in</Link>
          </div>
        </div>
      </div>
    </div>
  )
}
