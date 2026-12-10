export interface LoginRequest {
  email: string
  password: string
}

export interface LoginResponse {
  accessToken: string
  tokenType: string
  expiresIn: number
  userId: number
  name: string
  email: string
}

export interface CurrentUser {
  userId: number
  name: string
  email: string
}

export interface BusinessMembership {
  businessId: number
  businessName: string
  role: 'OWNER' | 'ADMIN' | 'EMPLOYEE'
}