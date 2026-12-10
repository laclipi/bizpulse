import api from '../../../lib/api'
import type { DashboardResponse } from '../types/dashboard.types'

export const getDashboard = async (
  from?: string,
  to?: string,
): Promise<DashboardResponse> => {
  const response = await api.get<DashboardResponse>('/dashboard', {
    params: { from, to },
  })

  return response.data
}