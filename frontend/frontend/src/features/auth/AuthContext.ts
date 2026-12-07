import { createContext } from 'react'
import type { LoginRequest, Session } from '../../types/auth'

export interface AuthContextValue {
  session: Session | null
  login: (request: LoginRequest) => Promise<void>
  logout: () => void
}

export const AuthContext = createContext<AuthContextValue | null>(null)