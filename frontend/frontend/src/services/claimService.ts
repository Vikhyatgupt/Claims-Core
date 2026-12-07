import type { ClaimListResponse } from '../types/claim'
import { apiFetch } from './api'

export function listClaims(page = 0, size = 20): Promise<ClaimListResponse> {
  return apiFetch<ClaimListResponse>(`/api/claims?page=${page}&size=${size}`)
}