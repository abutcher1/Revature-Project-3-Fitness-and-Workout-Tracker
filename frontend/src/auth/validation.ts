// Client-side checks that mirror the backend's Bean Validation rules, so users get
// instant feedback. The backend still validates everything.

export type FieldErrors = Partial<Record<string, string>>

const USERNAME_PATTERN = /^[A-Za-z0-9_.-]+$/
const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

export function validateUsername(username: string): string | undefined {
  const value = username.trim()
  if (!value) return 'Username is required.'
  if (value.length < 3 || value.length > 50) return 'Username must be 3–50 characters.'
  if (!USERNAME_PATTERN.test(value)) return "Use only letters, numbers, '.', '_' and '-'."
  return undefined
}

/** Email is optional: blank is valid, anything else must look like an email. */
export function validateEmail(email: string): string | undefined {
  const value = email.trim()
  if (!value) return undefined
  if (!EMAIL_PATTERN.test(value)) return 'Enter a valid email address.'
  return undefined
}

export function validatePassword(password: string): string | undefined {
  if (!password) return 'Password is required.'
  if (password.length < 8 || password.length > 72) return 'Password must be 8–72 characters.'
  return undefined
}

/** Blank email is sent as null (no email). */
export function emailOrNull(email: string): string | null {
  return email.trim() || null
}

/** Drops empty entries so `Object.keys(errors).length === 0` means valid. */
export function compact(errors: FieldErrors): FieldErrors {
  return Object.fromEntries(Object.entries(errors).filter(([, message]) => message))
}
