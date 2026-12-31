import { useState, type FormEvent } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { getErrorMessage, getFieldErrors } from '../api/errors.ts'
import { useAuth } from '../auth/useAuth.ts'
import {
  compact,
  emailOrNull,
  validateEmail,
  validatePassword,
  validateUsername,
  type FieldErrors,
} from '../auth/validation.ts'
import FormField from '../components/FormField.tsx'

export default function RegisterPage() {
  const { user, register } = useAuth()
  const navigate = useNavigate()

  const [form, setForm] = useState({ username: '', email: '', password: '', confirmPassword: '' })
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({})
  const [error, setError] = useState<string | null>(null)
  const [submitting, setSubmitting] = useState(false)

  if (user) {
    return <Navigate to="/" replace />
  }

  const update = (field: keyof typeof form) => (e: React.ChangeEvent<HTMLInputElement>) =>
    setForm((prev) => ({ ...prev, [field]: e.target.value }))

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    const errors = compact({
      username: validateUsername(form.username),
      email: validateEmail(form.email),
      password: validatePassword(form.password),
      confirmPassword:
        form.confirmPassword === form.password ? undefined : 'Passwords do not match.',
    })
    setFieldErrors(errors)
    setError(null)
    if (Object.keys(errors).length > 0) return

    setSubmitting(true)
    try {
      await register({
        username: form.username.trim(),
        email: emailOrNull(form.email),
        password: form.password,
      })
      navigate('/', { replace: true })
    } catch (err) {
      setFieldErrors(getFieldErrors(err))
      setError(getErrorMessage(err, 'Registration failed. Please try again.'))
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <section className="auth-card">
      <h1>Create an account</h1>
      <p className="muted required-note">
        <span className="required-mark">*</span> Fields are required.
      </p>
      <form onSubmit={handleSubmit} noValidate>
        <FormField
          required
          label="Username"
          name="username"
          autoComplete="username"
          value={form.username}
          onChange={update('username')}
          error={fieldErrors.username}
        />
        <FormField
          label="Email (optional)"
          name="email"
          type="email"
          autoComplete="email"
          value={form.email}
          onChange={update('email')}
          error={fieldErrors.email}
        />
        <FormField
          required
          label="Password"
          name="password"
          type="password"
          autoComplete="new-password"
          value={form.password}
          onChange={update('password')}
          error={fieldErrors.password}
        />
        <FormField
          required
          label="Confirm password"
          name="confirmPassword"
          type="password"
          autoComplete="new-password"
          value={form.confirmPassword}
          onChange={update('confirmPassword')}
          error={fieldErrors.confirmPassword}
        />
        {error && (
          <p className="form-error" role="alert">
            {error}
          </p>
        )}
        <button type="submit" className="primary" disabled={submitting}>
          {submitting ? 'Creating account…' : 'Create account'}
        </button>
      </form>
      <p>
        Existing User: <Link to="/login">Log in</Link>
      </p>
    </section>
  )
}
