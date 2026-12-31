import { useState, type FormEvent } from 'react'
import { usersApi } from '../api/auth.ts'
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

/** Account settings for the logged-in user (US-05). Rendered under ProtectedRoute. */
export default function ProfilePage() {
  const { user } = useAuth()
  if (!user) return null

  return (
    <section>
      <h1>Your account</h1>
      <p className="muted">Member since {new Date(user.createdAt).toLocaleDateString()}</p>
      <ProfileForm />
      <ChangePasswordForm />
    </section>
  )
}

function ProfileForm() {
  const { user, setUser } = useAuth()
  const [username, setUsername] = useState(user?.username ?? '')
  const [email, setEmail] = useState(user?.email ?? '')
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({})
  const [error, setError] = useState<string | null>(null)
  const [success, setSuccess] = useState<string | null>(null)
  const [saving, setSaving] = useState(false)

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    const errors = compact({ username: validateUsername(username), email: validateEmail(email) })
    setFieldErrors(errors)
    setError(null)
    setSuccess(null)
    if (Object.keys(errors).length > 0) return

    setSaving(true)
    try {
      const updated = await usersApi.updateMe({
        username: username.trim(),
        email: emailOrNull(email),
      })
      setUser(updated)
      setUsername(updated.username)
      setEmail(updated.email ?? '')
      setSuccess('Profile updated.')
    } catch (err) {
      setFieldErrors(getFieldErrors(err))
      setError(getErrorMessage(err, 'Could not update your profile.'))
    } finally {
      setSaving(false)
    }
  }

  return (
    <form className="card" onSubmit={handleSubmit} noValidate>
      <h2>Profile</h2>
      <FormField
        label="Username"
        name="username"
        autoComplete="username"
        value={username}
        onChange={(e) => setUsername(e.target.value)}
        error={fieldErrors.username}
      />
      <FormField
        label="Email (optional)"
        name="email"
        type="email"
        autoComplete="email"
        value={email}
        onChange={(e) => setEmail(e.target.value)}
        error={fieldErrors.email}
      />
      {error && (
        <p className="form-error" role="alert">
          {error}
        </p>
      )}
      {success && (
        <p className="form-success" role="status">
          {success}
        </p>
      )}
      <button type="submit" className="primary" disabled={saving}>
        {saving ? 'Saving…' : 'Save changes'}
      </button>
    </form>
  )
}

function ChangePasswordForm() {
  const empty = { currentPassword: '', newPassword: '', confirmPassword: '' }
  const [form, setForm] = useState(empty)
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({})
  const [error, setError] = useState<string | null>(null)
  const [success, setSuccess] = useState<string | null>(null)
  const [saving, setSaving] = useState(false)

  const update = (field: keyof typeof form) => (e: React.ChangeEvent<HTMLInputElement>) =>
    setForm((prev) => ({ ...prev, [field]: e.target.value }))

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    const errors = compact({
      currentPassword: form.currentPassword ? undefined : 'Current password is required.',
      newPassword: validatePassword(form.newPassword),
      confirmPassword:
        form.confirmPassword === form.newPassword ? undefined : 'Passwords do not match.',
    })
    setFieldErrors(errors)
    setError(null)
    setSuccess(null)
    if (Object.keys(errors).length > 0) return

    setSaving(true)
    try {
      await usersApi.changePassword({
        currentPassword: form.currentPassword,
        newPassword: form.newPassword,
      })
      setForm(empty)
      setSuccess('Password changed.')
    } catch (err) {
      setFieldErrors(getFieldErrors(err))
      setError(getErrorMessage(err, 'Could not change your password.'))
    } finally {
      setSaving(false)
    }
  }

  return (
    <form className="card" onSubmit={handleSubmit} noValidate>
      <h2>Change password</h2>
      <FormField
        label="Current password"
        name="currentPassword"
        type="password"
        autoComplete="current-password"
        value={form.currentPassword}
        onChange={update('currentPassword')}
        error={fieldErrors.currentPassword}
      />
      <FormField
        label="New password"
        name="newPassword"
        type="password"
        autoComplete="new-password"
        value={form.newPassword}
        onChange={update('newPassword')}
        error={fieldErrors.newPassword}
      />
      <FormField
        label="Confirm new password"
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
      {success && (
        <p className="form-success" role="status">
          {success}
        </p>
      )}
      <button type="submit" className="primary" disabled={saving}>
        {saving ? 'Saving…' : 'Change password'}
      </button>
    </form>
  )
}
