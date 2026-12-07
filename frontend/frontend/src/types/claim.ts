export interface ClaimSummary {
  id: number
  claimNumber: string
  stage: string
  createdAt: string
}

export interface ClaimListResponse {
  companyId: number
  companyName: string
  total: number
  page: number
  size: number
  items: ClaimSummary[]
}