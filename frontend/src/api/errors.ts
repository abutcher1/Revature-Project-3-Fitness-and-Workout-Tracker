import axios from 'axios'

/** Spring's problem+json error body (see GlobalExceptionHandler / AuthExceptionHandler). */
interface ProblemDetail {
  detail?: string
  errors?: Record<string, string>
}

function problemOf(error: unknown): ProblemDetail | undefined {
  return axios.isAxiosError<ProblemDetail>(error) ? error.response?.data : undefined
}

/** A user-facing message for any failed request (US-12). */
export function getErrorMessage(error: unknown, fallback = 'Something went wrong. Please try again.'): string {
  if (axios.isAxiosError(error) && !error.response) {
    return 'Cannot reach the server. Check your connection and try again.'
  }
  return problemOf(error)?.detail ?? fallback
}

/** Per-field validation messages from a 400 response, keyed by field name. */
export function getFieldErrors(error: unknown): Record<string, string> {
  return problemOf(error)?.errors ?? {}
}
