import type { LoginRequest, LoginResponse } from '../types/auth'
import { apiFetch } from './api'

export function login(request: LoginRequest): Promise<LoginResponse> {
  return apiFetch<LoginResponse>('/api/auth/login', {
    method: 'POST',
    body: JSON.stringify(request),
  })
}