import type {
  AuthResponse,
  ChangePasswordRequest,
  LoginRequest,
  RegisterRequest,
  UpdateProfileRequest,
  User,
} from '../types/auth.ts'
import { apiClient } from './client.ts'

export const authApi = {
  register: (request: RegisterRequest) =>
    apiClient.post<AuthResponse>('/auth/register', request).then((res) => res.data),

  login: (request: LoginRequest) =>
    apiClient.post<AuthResponse>('/auth/login', request).then((res) => res.data),
}

export const usersApi = {
  getMe: () => apiClient.get<User>('/users/me').then((res) => res.data),

  updateMe: (request: UpdateProfileRequest) =>
    apiClient.put<User>('/users/me', request).then((res) => res.data),

  changePassword: (request: ChangePasswordRequest) =>
    apiClient.put<void>('/users/me/password', request).then(() => undefined),
}
