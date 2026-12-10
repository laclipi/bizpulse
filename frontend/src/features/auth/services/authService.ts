import api from '../../../lib/api'
import type {
  BusinessMembership,
  CurrentUser,
  LoginRequest,
  LoginResponse,
} from '../types/auth.types'

export const login = async (credentials: LoginRequest): Promise<LoginResponse> => {
  const response = await api.post<LoginResponse>('/auth/login', credentials)

  return response.data
}

export const getMyBusinesses = async (): Promise<BusinessMembership[]> => {
  const response = await api.get<BusinessMembership[]>('/auth/me/businesses')

  return response.data
}

export const getCurrentUser = async (): Promise<CurrentUser> => {
  const response = await api.get<CurrentUser>('/auth/me')

  return response.data
}