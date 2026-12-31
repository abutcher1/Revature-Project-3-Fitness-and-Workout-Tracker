/** Mirrors com.revature.fitness.dto.UserResponse. */
export interface User {
  id: number
  username: string
  /** Optional */
  email: string | null
  /** ISO timestamp */
  createdAt: string
}

/** Mirrors com.revature.fitness.dto.AuthResponse. */
export interface AuthResponse {
  token: string
  /** ISO timestamp */
  expiresAt: string
  user: User
}

export interface LoginRequest {
  username: string
  password: string
}

export interface RegisterRequest {
  username: string
  email: string | null
  password: string
}

export interface UpdateProfileRequest {
  username: string
  email: string | null
}

export interface ChangePasswordRequest {
  currentPassword: string
  newPassword: string
}
