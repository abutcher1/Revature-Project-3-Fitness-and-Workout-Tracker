import { createContext } from 'react'
import type { LoginRequest, RegisterRequest, User } from '../types/auth.ts'

export interface AuthContextValue {
  /** The logged-in user, or null when logged out. */
  user: User | null
  /** True while restoring a saved session on page load. */
  initializing: boolean
  login: (request: LoginRequest) => Promise<void>
  register: (request: RegisterRequest) => Promise<void>
  logout: () => void
  /** Replaces the cached user after a profile update. */
  setUser: (user: User) => void
}

export const AuthContext = createContext<AuthContextValue | null>(null)
