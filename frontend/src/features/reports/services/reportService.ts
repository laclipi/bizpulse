
import api from '../../../lib/api'
import type { ReportResponse } from '../types/report.types'

export const getReport = async (
  from: string,
  to: string,
): Promise<ReportResponse> => {
  const response = await api.get<ReportResponse>('/reports', {
    params: { from, to },
  })

  return response.data
}

export const exportReport = async (from: string, to: string): Promise<Blob> => {
  const response = await api.get('/reports/export', {
    params: { from, to },
    responseType: 'blob',
  })

  return response.data
}
