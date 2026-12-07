export interface LoginRequest {
  username: string
  password: string
}

export interface LoginResponse {
  token: string
  tokenType: string
  expiresInSeconds: number
  username: string
  fullName: string
  role: string
  companyId: number
  companyName: string
}

export type Session = LoginResponse