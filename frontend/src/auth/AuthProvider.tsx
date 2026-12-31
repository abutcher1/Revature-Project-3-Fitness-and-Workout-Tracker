import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react'
import { authApi, usersApi } from '../api/auth.ts'
import { setUnauthorizedHandler } from '../api/client.ts'
import type { AuthResponse, LoginRequest, RegisterRequest, User } from '../types/auth.ts'
import { AuthContext, type AuthContextValue } from './AuthContext.ts'
import { tokenStorage } from './tokenStorage.ts'

/** Holds client-side auth state for the whole app. Wrap the router with this. */
export default function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null)
  // Only need to restore a session if a token was saved from a previous visit.
  const [initializing, setInitializing] = useState(() => tokenStorage.get() !== null)

  const logout = useCallback(() => {
    tokenStorage.clear()
    setUser(null)
  }, [])

  // Any 401 from the API (expired or invalid token) logs the user out.
  useEffect(() => {
    setUnauthorizedHandler(() => setUser(null))
    return () => setUnauthorizedHandler(null)
  }, [])

  // Restore the session on page load.
  useEffect(() => {
    if (!initializing) return
    usersApi
      .getMe()
      .then(setUser)
      .catch(() => tokenStorage.clear())
      .finally(() => setInitializing(false))
  }, [initializing])

  const startSession = useCallback((response: AuthResponse) => {
    tokenStorage.set(response.token, response.expiresAt)
    setUser(response.user)
  }, [])

  const login = useCallback(
    async (request: LoginRequest) => startSession(await authApi.login(request)),
    [startSession],
  )

  const register = useCallback(
    async (request: RegisterRequest) => startSession(await authApi.register(request)),
    [startSession],
  )

  const value = useMemo<AuthContextValue>(
    () => ({ user, initializing, login, register, logout, setUser }),
    [user, initializing, login, register, logout],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
