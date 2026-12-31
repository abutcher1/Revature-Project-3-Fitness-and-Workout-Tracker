const TOKEN_KEY = 'fitness.token'
const EXPIRES_KEY = 'fitness.tokenExpiresAt'

/** Persists the login token so the user stays logged in across page reloads (US-14). */
export const tokenStorage = {
  /** The saved token, or null if there is none or it has expired. */
  get(): string | null {
    const token = localStorage.getItem(TOKEN_KEY)
    const expiresAt = localStorage.getItem(EXPIRES_KEY)
    if (!token || !expiresAt || new Date(expiresAt).getTime() <= Date.now()) {
      tokenStorage.clear()
      return null
    }
    return token
  },

  set(token: string, expiresAt: string) {
    localStorage.setItem(TOKEN_KEY, token)
    localStorage.setItem(EXPIRES_KEY, expiresAt)
  },

  clear() {
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(EXPIRES_KEY)
  },
}
